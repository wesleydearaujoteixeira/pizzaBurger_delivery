package com.delivery.application.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ConfirmRegistrationRequest(
        @NotBlank @Email @Size(max = 160) String email,
        @NotBlank @Pattern(regexp = "\\d{6}", message = "Codigo deve ter 6 digitos") String code
) {}
