package com.delivery.application.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank @Size(min = 2, max = 120) String name,
        @Size(max = 20)
        @Pattern(regexp = "[0-9()+\\-\\s]*", message = "Telefone deve conter apenas numeros")
        String phone
) {}
