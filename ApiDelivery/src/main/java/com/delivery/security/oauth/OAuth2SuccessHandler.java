package com.delivery.security.oauth;

import com.delivery.domain.entity.User;
import com.delivery.domain.repository.UserRepository;
import com.delivery.security.jwt.AuthCookieFactory;
import com.delivery.security.jwt.JwtService;
import com.delivery.security.jwt.TokenProvider;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

/**
 * Apos o Google autenticar, emite os cookies JWT proprios e redireciona
 * de volta ao frontend que iniciou o login (cookie capturado pelo
 * OAuth2OriginCaptureFilter), caindo em app.frontend-url como padrao.
 */
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final TokenProvider tokenProvider;
    private final AuthCookieFactory cookieFactory;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");

        User user = userRepository.findByEmail(email).orElseThrow();

        String accessToken = jwtService.generateAccessToken(
                user.getUuid(), user.getEmail(), user.getRole().name());
        String refreshToken = tokenProvider.issue(user);

        response.addHeader(HttpHeaders.SET_COOKIE, cookieFactory.accessToken(accessToken).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, cookieFactory.refreshToken(refreshToken).toString());

        String target = originatingFrontend(request).orElse(frontendUrl);
        expireOriginCookie(response);
        getRedirectStrategy().sendRedirect(request, response, target + "/auth/callback");
    }

    /** Origem capturada no inicio do fluxo, se ainda estiver na lista de permitidas. */
    private Optional<String> originatingFrontend(HttpServletRequest request) {
        if (request.getCookies() == null) return Optional.empty();
        return Arrays.stream(request.getCookies())
                .filter(c -> OAuth2OriginCaptureFilter.ORIGIN_COOKIE.equals(c.getName()))
                .map(Cookie::getValue)
                .filter(origin -> Arrays.stream(allowedOrigins.split(","))
                        .map(String::trim)
                        .anyMatch(origin::equals))
                .findFirst();
    }

    private void expireOriginCookie(HttpServletResponse response) {
        ResponseCookie expired = ResponseCookie.from(OAuth2OriginCaptureFilter.ORIGIN_COOKIE, "")
                .httpOnly(true).sameSite("Lax").path("/").maxAge(0).build();
        response.addHeader(HttpHeaders.SET_COOKIE, expired.toString());
    }
}
