package com.delivery.application.dto.catalog;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        UUID uuid,
        String name,
        String description,
        String type,
        BigDecimal basePrice,
        String imageUrl,
        String categorySlug
) {}
