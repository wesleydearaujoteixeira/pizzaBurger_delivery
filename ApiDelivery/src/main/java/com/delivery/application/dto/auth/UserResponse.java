package com.delivery.application.dto.auth;

import java.util.UUID;

public record UserResponse(
        UUID uuid,
        String name,
        String email,
        String avatarUrl,
        String phone,
        String provider,
        String role
) {}
