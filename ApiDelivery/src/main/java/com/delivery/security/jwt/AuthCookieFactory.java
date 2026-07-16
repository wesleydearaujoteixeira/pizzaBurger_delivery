package com.delivery.security.jwt;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Centraliza a criacao dos cookies de autenticacao:
 * HttpOnly + Secure + SameSite=Lax, nunca acessiveis via JavaScript.
 */
@Component
public class AuthCookieFactory {

    public static final String REFRESH_TOKEN_COOKIE = "refresh_token";

    @Value("${app.cookies.secure}")
    private boolean secure;

    @Value("${app.jwt.access-token-minutes}")
    private long accessMinutes;

    @Value("${app.jwt.refresh-token-days}")
    private long refreshDays;

    public ResponseCookie accessToken(String token) {
        return build(JwtAuthenticationFilter.ACCESS_TOKEN_COOKIE, token,
                "/", Duration.ofMinutes(accessMinutes));
    }

    public ResponseCookie refreshToken(String token) {
        // Path restrito: o refresh token so trafega nos endpoints de auth
        return build(REFRESH_TOKEN_COOKIE, token,
                "/api/v1/auth", Duration.ofDays(refreshDays));
    }

    public ResponseCookie expiredAccessToken() {
        return build(JwtAuthenticationFilter.ACCESS_TOKEN_COOKIE, "", "/", Duration.ZERO);
    }

    public ResponseCookie expiredRefreshToken() {
        return build(REFRESH_TOKEN_COOKIE, "", "/api/v1/auth", Duration.ZERO);
    }

    private ResponseCookie build(String name, String value, String path, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path(path)
                .maxAge(maxAge)
                .build();
    }
}
