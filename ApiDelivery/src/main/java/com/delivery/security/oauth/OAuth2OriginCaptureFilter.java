package com.delivery.security.oauth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Ao iniciar o fluxo OAuth2 (/oauth2/authorization/*), guarda em um cookie
 * de curta duracao a origem (frontend) que disparou o login, para que o
 * OAuth2SuccessHandler devolva o usuario exatamente para ela.
 * So aceita origens presentes em app.cors.allowed-origins (evita open redirect).
 */
// Antes da security chain (ordem -100): /oauth2/authorization/* responde
// o redirect dentro dela e filtros posteriores nunca executariam.
@Component
@Order(-101)
public class OAuth2OriginCaptureFilter extends OncePerRequestFilter {

    public static final String ORIGIN_COOKIE = "oauth2_origin";

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        if (request.getRequestURI().startsWith("/oauth2/authorization")) {
            String origin = refererOrigin(request);
            if (origin != null && allowedOrigins().contains(origin)) {
                ResponseCookie cookie = ResponseCookie.from(ORIGIN_COOKIE, origin)
                        .httpOnly(true)
                        .sameSite("Lax")
                        .path("/")
                        .maxAge(Duration.ofMinutes(5))
                        .build();
                response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            }
        }
        chain.doFilter(request, response);
    }

    /** Extrai scheme://host[:porta] do Referer, se presente e valido. */
    private String refererOrigin(HttpServletRequest request) {
        String referer = request.getHeader(HttpHeaders.REFERER);
        if (referer == null) return null;
        try {
            URI uri = URI.create(referer);
            if (uri.getScheme() == null || uri.getHost() == null) return null;
            String origin = uri.getScheme() + "://" + uri.getHost();
            return uri.getPort() == -1 ? origin : origin + ":" + uri.getPort();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private List<String> allowedOrigins() {
        return Arrays.stream(allowedOrigins.split(",")).map(String::trim).toList();
    }
}
