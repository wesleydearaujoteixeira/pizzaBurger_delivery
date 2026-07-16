package com.delivery.application.dto.catalog;

import com.delivery.domain.enums.ProductType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequest(
        @NotNull UUID categoryUuid,
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 600) String description,
        @NotNull ProductType type,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal basePrice
) {}
