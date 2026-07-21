package com.delivery.application.dto.order;

import com.delivery.domain.enums.PizzaBorder;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record OrderItemRequest(
        @NotNull UUID productUuid,
        @Min(1) @Max(50) int quantity,
        /** Segundo sabor (meio a meio) — apenas para pizzas. */
        UUID halfFlavorUuid,
        /** Borda recheada — apenas para pizzas; nulo equivale a NONE. */
        PizzaBorder border
) {}
