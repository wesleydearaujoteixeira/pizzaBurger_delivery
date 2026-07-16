package com.delivery.api.controller;

import com.delivery.application.dto.auth.DeleteAccountRequest;
import com.delivery.application.dto.auth.UpdateProfileRequest;
import com.delivery.application.dto.auth.UserResponse;
import com.delivery.application.mapper.UserMapper;
import com.delivery.application.service.UserService;
import com.delivery.security.jwt.AuthCookieFactory;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/me")
@RequiredArgsConstructor
public class MeController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final AuthCookieFactory cookieFactory;

    @GetMapping
    public UserResponse me(@AuthenticationPrincipal String userUuid) {
        return userMapper.toResponse(userService.findByUuid(UUID.fromString(userUuid)));
    }

    @Operation(summary = "Atualiza o perfil do usuario logado",
            description = "Multipart: parte 'data' com o JSON (name, phone) e parte 'avatar' "
                    + "opcional com a foto (JPEG, PNG ou WebP, ate 5MB). A foto fica no banco "
                    + "e e servida em GET /api/v1/users/{uuid}/avatar.")
    @PatchMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponse updateProfile(
            @AuthenticationPrincipal String userUuid,
            @RequestPart("data") @Valid UpdateProfileRequest data,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        return userMapper.toResponse(
                userService.updateProfile(UUID.fromString(userUuid), data, avatar));
    }

    @Operation(summary = "Exclui a conta do usuario logado",
            description = "Conta local exige a senha atual no corpo. Os dados pessoais sao "
                    + "anonimizados e a sessao e encerrada.")
    @DeleteMapping
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal String userUuid,
            @RequestBody(required = false) DeleteAccountRequest request) {
        userService.deleteAccount(
                UUID.fromString(userUuid),
                request == null ? null : request.password());
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookieFactory.expiredAccessToken().toString())
                .header(HttpHeaders.SET_COOKIE, cookieFactory.expiredRefreshToken().toString())
                .build();
    }
}
