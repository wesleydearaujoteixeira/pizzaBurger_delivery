package com.delivery.application.service;

import com.delivery.application.dto.auth.ConfirmRegistrationRequest;
import com.delivery.application.dto.auth.LoginRequest;
import com.delivery.application.dto.auth.RegisterRequest;
import com.delivery.application.dto.auth.RegistrationPendingResponse;
import com.delivery.application.dto.auth.ResendCodeRequest;
import com.delivery.common.exception.BusinessException;
import com.delivery.domain.entity.EmailVerification;
import com.delivery.domain.entity.User;
import com.delivery.domain.enums.AuthProvider;
import com.delivery.domain.enums.RoleName;
import com.delivery.domain.repository.EmailVerificationRepository;
import com.delivery.domain.repository.UserRepository;
import com.delivery.security.jwt.JwtService;
import com.delivery.security.jwt.TokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final EmailVerificationRepository verificationRepository;
    private final VerificationMailService mailService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenProvider tokenProvider;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.verification.code-ttl-minutes}")
    private long codeTtlMinutes;

    @Value("${app.verification.max-attempts}")
    private int maxAttempts;

    @Value("${app.verification.resend-cooldown-seconds}")
    private long resendCooldownSeconds;

    @Value("${app.verification.max-resends}")
    private int maxResends;

    /**
     * Inicio do cadastro: a conta NAO e criada aqui. Guardamos um cadastro
     * pendente (senha e codigo apenas como hash) e enviamos o codigo de
     * confirmacao para o e-mail informado — a conta so nasce no confirm.
     */
    @Transactional
    public RegistrationPendingResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email);
        Instant now = Instant.now();

        EmailVerification pending = verificationRepository.findByEmail(email).orElse(null);
        if (pending != null) {
            // Repetir o cadastro substitui o pendente, mas respeita o
            // cooldown de envio (protecao contra flood de e-mails)
            enforceSendCooldown(pending, now);
            pending.setName(request.name().trim());
            pending.setPasswordHash(passwordEncoder.encode(request.password()));
            pending.setAttempts(0);
            pending.setResendCount(0);
        } else {
            pending = EmailVerification.builder()
                    .email(email)
                    .name(request.name().trim())
                    .passwordHash(passwordEncoder.encode(request.password()))
                    .build();
        }
        issueAndSendCode(pending, now);
        return pendingResponse(pending, now);
    }

    /**
     * Confirmacao do codigo. noRollbackFor garante que o contador de
     * tentativas erradas seja persistido mesmo quando respondemos erro —
     * sem isso o rollback zeraria o contador e liberaria forca bruta.
     */
    @Transactional(noRollbackFor = BusinessException.class)
    public AuthResult confirmRegistration(ConfirmRegistrationRequest request) {
        String email = normalizeEmail(request.email());
        Instant now = Instant.now();
        EmailVerification pending = verificationRepository.findByEmail(email)
                .orElseThrow(AuthService::invalidCode);

        if (pending.isExpired(now)) {
            verificationRepository.delete(pending);
            throw new BusinessException(
                    "Codigo expirado. Cadastre-se novamente para receber um novo.", HttpStatus.GONE);
        }
        if (pending.getAttempts() >= maxAttempts) {
            verificationRepository.delete(pending);
            throw new BusinessException(
                    "Muitas tentativas invalidas. Cadastre-se novamente para receber um novo codigo.",
                    HttpStatus.TOO_MANY_REQUESTS);
        }
        if (!passwordEncoder.matches(request.code(), pending.getCodeHash())) {
            pending.setAttempts(pending.getAttempts() + 1);
            verificationRepository.saveAndFlush(pending);
            throw invalidCode();
        }
        // Corrida: o mesmo e-mail pode ter virado conta (ex.: login Google)
        // entre o inicio do cadastro e a confirmacao
        ensureEmailAvailable(email);

        User user = User.builder()
                .name(pending.getName())
                .email(email)
                .passwordHash(pending.getPasswordHash())
                .provider(AuthProvider.LOCAL)
                .role(RoleName.CUSTOMER)
                .build();
        userRepository.save(user);
        verificationRepository.delete(pending); // codigo e de uso unico
        return issueTokens(user);
    }

    /** Reenvio do codigo, com cooldown e limite por cadastro pendente. */
    @Transactional
    public RegistrationPendingResponse resendCode(ResendCodeRequest request) {
        String email = normalizeEmail(request.email());
        Instant now = Instant.now();
        EmailVerification pending = verificationRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(
                        "Nenhum cadastro pendente para este email. Cadastre-se novamente.",
                        HttpStatus.NOT_FOUND));
        enforceSendCooldown(pending, now);
        if (pending.getResendCount() >= maxResends) {
            throw new BusinessException(
                    "Limite de reenvios atingido. Cadastre-se novamente em alguns minutos.",
                    HttpStatus.TOO_MANY_REQUESTS);
        }
        pending.setResendCount(pending.getResendCount() + 1);
        pending.setAttempts(0);
        issueAndSendCode(pending, now);
        return pendingResponse(pending, now);
    }

    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .filter(u -> u.getPasswordHash() != null)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                // Mensagem generica: nao revelar se o email existe
                .orElseThrow(() -> new BusinessException(
                        "Credenciais invalidas", HttpStatus.UNAUTHORIZED));
        return issueTokens(user);
    }

    @Transactional
    public AuthResult refresh(String rawRefreshToken) {
        return tokenProvider.rotate(rawRefreshToken)
                .map(rotation -> new AuthResult(
                        rotation.user(),
                        jwtService.generateAccessToken(
                                rotation.user().getUuid(),
                                rotation.user().getEmail(),
                                rotation.user().getRole().name()),
                        rotation.newRefreshToken()))
                .orElseThrow(() -> new BusinessException(
                        "Sessao expirada. Faca login novamente.", HttpStatus.UNAUTHORIZED));
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        tokenProvider.revoke(rawRefreshToken);
    }

    /** Gera codigo novo (SecureRandom), guarda so o hash e envia por e-mail. */
    private void issueAndSendCode(EmailVerification pending, Instant now) {
        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        pending.setCodeHash(passwordEncoder.encode(code));
        pending.setExpiresAt(now.plus(codeTtlMinutes, ChronoUnit.MINUTES));
        pending.setLastSentAt(now);
        verificationRepository.save(pending);
        // Envio dentro da transacao: se o e-mail falhar, o pendente nao fica
        // salvo e o usuario pode tentar de novo imediatamente
        mailService.sendVerificationCode(pending.getEmail(), pending.getName(), code, codeTtlMinutes);
    }

    private void enforceSendCooldown(EmailVerification pending, Instant now) {
        Instant nextAllowed = pending.getLastSentAt().plusSeconds(resendCooldownSeconds);
        if (now.isBefore(nextAllowed)) {
            long waitSeconds = Duration.between(now, nextAllowed).toSeconds() + 1;
            throw new BusinessException(
                    "Aguarde " + waitSeconds + "s para pedir um novo codigo.",
                    HttpStatus.TOO_MANY_REQUESTS);
        }
    }

    private void ensureEmailAvailable(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Email ja cadastrado", HttpStatus.CONFLICT);
        }
    }

    private RegistrationPendingResponse pendingResponse(EmailVerification pending, Instant now) {
        return new RegistrationPendingResponse(
                pending.getEmail(),
                Duration.between(now, pending.getExpiresAt()).toSeconds(),
                resendCooldownSeconds);
    }

    /** Mensagem unica para codigo errado/inexistente: nao da pistas a atacantes. */
    private static BusinessException invalidCode() {
        return new BusinessException(
                "Codigo invalido. Confira o e-mail e tente novamente.",
                HttpStatus.UNPROCESSABLE_ENTITY);
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private AuthResult issueTokens(User user) {
        String access = jwtService.generateAccessToken(
                user.getUuid(), user.getEmail(), user.getRole().name());
        String refresh = tokenProvider.issue(user);
        return new AuthResult(user, access, refresh);
    }

    public record AuthResult(User user, String accessToken, String refreshToken) {}
}
