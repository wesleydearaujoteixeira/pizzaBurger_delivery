package com.delivery.application.dto.order;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID productUuid,
        String name,
        String imageUrl,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal totalPrice,
        /** Segundo sabor quando meio a meio (nulo para pizza inteira). */
        String halfFlavorName,
        /** Borda recheada: NONE, REQUEIJAO, CATUPIRY, CREAM_CHEESE, CHEDDAR, CHOCOLATE, AVELA. */
        String border
) {}
