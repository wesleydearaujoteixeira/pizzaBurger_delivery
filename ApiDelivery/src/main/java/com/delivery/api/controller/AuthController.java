package com.delivery.api.controller;

import com.delivery.application.dto.auth.ConfirmRegistrationRequest;
import com.delivery.application.dto.auth.LoginRequest;
import com.delivery.application.dto.auth.RegisterRequest;
import com.delivery.application.dto.auth.RegistrationPendingResponse;
import com.delivery.application.dto.auth.ResendCodeRequest;
import com.delivery.application.dto.auth.UserResponse;
import com.delivery.application.mapper.UserMapper;
import com.delivery.application.service.AuthService;
import com.delivery.security.jwt.AuthCookieFactory;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthCookieFactory cookieFactory;
    private final UserMapper userMapper;

    /**
     * Passo 1 do cadastro: valida os dados e envia o codigo de confirmacao
     * para o e-mail. A conta so e criada no passo 2 (confirm).
     */
    @PostMapping("/register")
    public ResponseEntity<RegistrationPendingResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(authService.register(request));
    }

    /** Passo 2 do cadastro: confirma o codigo, cria a conta e ja autentica. */
    @PostMapping("/register/confirm")
    public ResponseEntity<UserResponse> confirmRegistration(
            @Valid @RequestBody ConfirmRegistrationRequest request) {
        AuthService.AuthResult result = authService.confirmRegistration(request);
        return withAuthCookies(result, HttpStatus.CREATED);
    }

    @PostMapping("/register/resend")
    public ResponseEntity<RegistrationPendingResponse> resendCode(
            @Valid @RequestBody ResendCodeRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(authService.resendCode(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthService.AuthResult result = authService.login(request);
        return withAuthCookies(result, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<UserResponse> refresh(
            @CookieValue(name = AuthCookieFactory.REFRESH_TOKEN_COOKIE, required = false)
            String refreshToken) {
        AuthService.AuthResult result = authService.refresh(refreshToken == null ? "" : refreshToken);
        return withAuthCookies(result, HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = AuthCookieFactory.REFRESH_TOKEN_COOKIE, required = false)
            String refreshToken) {
        if (refreshToken != null) {
            authService.logout(refreshToken);
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookieFactory.expiredAccessToken().toString())
                .header(HttpHeaders.SET_COOKIE, cookieFactory.expiredRefreshToken().toString())
                .build();
    }

    private ResponseEntity<UserResponse> withAuthCookies(
            AuthService.AuthResult result, HttpStatus status) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookieFactory.accessToken(result.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, cookieFactory.refreshToken(result.refreshToken()).toString())
                .body(userMapper.toResponse(result.user()));
    }
}
