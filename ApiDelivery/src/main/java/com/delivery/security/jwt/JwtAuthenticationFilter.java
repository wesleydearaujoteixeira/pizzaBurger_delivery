package com.delivery.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Le o access token do cookie HttpOnly (nunca de LocalStorage)
 * e popula o SecurityContext quando valido.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String ACCESS_TOKEN_COOKIE = "access_token";

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        extractToken(request).ifPresent(token -> authenticate(token));
        chain.doFilter(request, response);
    }

    private Optional<String> extractToken(HttpServletRequest request) {
        if (request.getCookies() == null) return Optional.empty();
        return Arrays.stream(request.getCookies())
                .filter(c -> ACCESS_TOKEN_COOKIE.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    private void authenticate(String token) {
        try {
            Claims claims = jwtService.parseAndValidate(token);
            var authority = new SimpleGrantedAuthority("ROLE_" + claims.get("role", String.class));
            var auth = new UsernamePasswordAuthenticationToken(
                    claims.getSubject(), null, List.of(authority));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (JwtException ignored) {
            // Token invalido/expirado: segue sem autenticacao;
            // o AuthenticationEntryPoint respondera 401 se a rota exigir auth.
        }
    }
}
