package com.delivery.application.dto.auth;

/** Resposta do cadastro iniciado: o front usa para montar a tela do codigo. */
public record RegistrationPendingResponse(
        String email,
        long expiresInSeconds,
        long resendCooldownSeconds
) {}
