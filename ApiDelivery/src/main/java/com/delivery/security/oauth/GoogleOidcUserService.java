package com.delivery.security.oauth;

import com.delivery.domain.entity.User;
import com.delivery.domain.enums.AuthProvider;
import com.delivery.domain.enums.RoleName;
import com.delivery.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * Google com scope openid entra pelo fluxo OIDC, entao o hook correto e o
 * oidcUserService (o userService comum de OAuth2 nao roda nesse fluxo).
 * No primeiro login com Google, cria o perfil automaticamente
 * (nome, email, foto, googleId). Em logins seguintes, sincroniza
 * a foto caso tenha mudado no Google.
 */
@Service
@RequiredArgsConstructor
public class GoogleOidcUserService extends OidcUserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(request);

        String googleId = oidcUser.getSubject();
        String email = oidcUser.getEmail();
        String name = oidcUser.getFullName();
        String pictureUrl = oidcUser.getPicture();

        if (email == null) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("email_not_found"), "Conta Google sem email disponivel");
        }

        User user = userRepository.findByEmail(email)
                .map(existing -> syncGoogleData(existing, googleId, pictureUrl))
                .orElseGet(() -> createFromGoogle(googleId, email, name, pictureUrl));

        userRepository.save(user);
        return oidcUser;
    }

    private User createFromGoogle(String googleId, String email, String name, String pictureUrl) {
        return User.builder()
                .name(name)
                .email(email)
                .googleId(googleId)
                .avatarUrl(pictureUrl)
                .provider(AuthProvider.GOOGLE)
                .role(RoleName.CUSTOMER)
                .build();
    }

    private User syncGoogleData(User user, String googleId, String pictureUrl) {
        if (user.getGoogleId() == null) {
            user.setGoogleId(googleId); // vincula conta local ao Google
        }
        if (!Objects.equals(user.getAvatarUrl(), pictureUrl)) {
            user.setAvatarUrl(pictureUrl); // foto mudou no Google: atualiza
        }
        return user;
    }
}
