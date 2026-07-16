package com.delivery.api.controller;

import com.delivery.application.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.UUID;

/**
 * Serve a foto de perfil armazenada no banco. Exige sessao (a rota nao
 * esta no permitAll); a URL gravada em users.avatar_url leva um ?v= que
 * muda a cada upload, entao o cache de 1h nunca mostra foto antiga.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserAvatarController {

    private final UserService userService;

    @Operation(summary = "Foto de perfil do usuario")
    @GetMapping("/{uuid}/avatar")
    public ResponseEntity<byte[]> avatar(@PathVariable UUID uuid) {
        UserService.AvatarData avatar = userService.getAvatar(uuid);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(avatar.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(avatar.data());
    }
}
