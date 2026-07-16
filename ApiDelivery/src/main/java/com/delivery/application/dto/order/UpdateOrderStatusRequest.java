package com.delivery.application.dto.order;

import com.delivery.domain.enums.OrderStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull OrderStatus status,
        /** Obrigatorio ao confirmar o pedido (RECEIVED -> PREPARING). */
        @Min(5) @Max(240) Integer estimatedMinutes
) {}
