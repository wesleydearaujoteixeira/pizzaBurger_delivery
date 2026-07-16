package com.delivery.application.dto.order;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID productUuid,
        String name,
        String imageUrl,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal totalPrice
) {}
