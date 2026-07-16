package com.delivery.application.dto.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank @Size(max = 80) String name,
        /** Opcional: gerado a partir do nome quando ausente. */
        @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*",
                message = "use apenas letras minusculas, numeros e hifens")
        @Size(max = 100) String slug,
        @Size(max = 50) String iconName,
        @PositiveOrZero Integer displayOrder
) {}
