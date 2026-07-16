package com.delivery.security.jwt;

import com.delivery.domain.entity.RefreshToken;
import com.delivery.domain.entity.User;
import com.delivery.domain.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Gerencia o ciclo de vida dos refresh tokens: emissao, rotacao e revogacao.
 * O token opaco e armazenado como hash SHA-256 - nunca em texto puro.
 */
@Component
@RequiredArgsConstructor
public class TokenProvider {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.refresh-token-days}")
    private long refreshTokenDays;

    @Transactional
    public String issue(User user) {
        String rawToken = generateOpaqueToken();
        RefreshToken entity = RefreshToken.builder()
                .user(user)
                .tokenHash(sha256(rawToken))
                .expiresAt(Instant.now().plusSeconds(refreshTokenDays * 86400))
                .build();
        refreshTokenRepository.save(entity);
        return rawToken;
    }

    /** Rotacao: revoga o token usado e emite um novo (protege contra roubo). */
    @Transactional
    public Optional<RotationResult> rotate(String rawToken) {
        return refreshTokenRepository.findByTokenHash(sha256(rawToken))
                .filter(RefreshToken::isActive)
                .map(current -> {
                    current.revoke();
                    return new RotationResult(current.getUser(), issue(current.getUser()));
                });
    }

    @Transactional
    public void revoke(String rawToken) {
        refreshTokenRepository.findByTokenHash(sha256(rawToken))
                .ifPresent(RefreshToken::revoke);
    }

    @Transactional
    public void revokeAllForUser(User user) {
        refreshTokenRepository.revokeAllByUser(user.getId());
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[64];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String value) {
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes()));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponivel", e);
        }
    }

    public record RotationResult(User user, String newRefreshToken) {}
}
