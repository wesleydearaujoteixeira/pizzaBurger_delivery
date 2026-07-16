package com.delivery.application.service;

import com.delivery.application.dto.auth.UpdateProfileRequest;
import com.delivery.common.exception.BusinessException;
import com.delivery.common.exception.ResourceNotFoundException;
import com.delivery.domain.entity.User;
import com.delivery.domain.entity.UserAvatar;
import com.delivery.domain.enums.RoleName;
import com.delivery.domain.repository.RefreshTokenRepository;
import com.delivery.domain.repository.UserAvatarRepository;
import com.delivery.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final Set<String> ALLOWED_IMAGE_TYPES =
            Set.of(MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, "image/webp");

    private final UserRepository userRepository;
    private final UserAvatarRepository avatarRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public User findByUuid(UUID uuid) {
        return userRepository.findByUuidAndDeletedAtIsNull(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario"));
    }

    @Transactional
    public User updateProfile(UUID uuid, UpdateProfileRequest request, MultipartFile avatar) {
        User user = findByUuid(uuid);
        user.setName(request.name().trim());
        user.setPhone(request.phone() == null || request.phone().isBlank()
                ? null : request.phone().trim());
        if (avatar != null && !avatar.isEmpty()) {
            saveAvatar(user, avatar);
        }
        return user;
    }

    @Transactional(readOnly = true)
    public AvatarData getAvatar(UUID userUuid) {
        return avatarRepository.findByUserUuidAndDeletedAtIsNull(userUuid)
                .map(a -> new AvatarData(a.getContentType(), a.getData()))
                .orElseThrow(() -> new ResourceNotFoundException("Avatar"));
    }

    /**
     * Exclusao de conta (LGPD): anonimiza os dados pessoais e faz soft
     * delete — pedidos antigos continuam integros apontando para a conta
     * anonimizada — e o e-mail original fica livre para um novo cadastro.
     */
    @Transactional
    public void deleteAccount(UUID uuid, String password) {
        User user = findByUuid(uuid);
        if (user.getRole() == RoleName.ADMIN) {
            throw new BusinessException(
                    "Conta de administrador nao pode ser excluida pelo aplicativo",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }
        // Conta local: confirmar a senha atual impede exclusao por sessao roubada
        if (user.getPasswordHash() != null
                && (password == null || !passwordEncoder.matches(password, user.getPasswordHash()))) {
            throw new BusinessException("Senha incorreta", HttpStatus.UNAUTHORIZED);
        }
        refreshTokenRepository.revokeAllByUser(user.getId());
        avatarRepository.deleteByUserId(user.getId()); // blob removido de verdade
        user.setName("Conta excluida");
        user.setEmail("excluido+" + user.getUuid() + "@conta-removida.local");
        user.setPasswordHash(null);
        user.setGoogleId(null);
        user.setAvatarUrl(null);
        user.setPhone(null);
        user.softDelete();
    }

    private void saveAvatar(User user, MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new BusinessException("Formato de imagem invalido. Use JPEG, PNG ou WebP",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }
        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException e) {
            throw new BusinessException("Falha ao ler a imagem enviada", HttpStatus.BAD_REQUEST);
        }
        UserAvatar entity = avatarRepository.findByUserId(user.getId())
                .orElseGet(() -> UserAvatar.builder().user(user).build());
        entity.setContentType(contentType);
        entity.setData(data);
        avatarRepository.save(entity);
        // O ?v= muda a cada upload para furar o cache do navegador
        user.setAvatarUrl("/api/v1/users/" + user.getUuid() + "/avatar?v=" + System.currentTimeMillis());
    }

    public record AvatarData(String contentType, byte[] data) {}
}
