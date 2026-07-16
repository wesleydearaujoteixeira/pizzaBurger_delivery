package com.delivery.application.dto.store;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

/** Atualizacao parcial: campos nulos ficam como estao. */
public record UpdateStoreStatusRequest(
        Boolean open,
        @DecimalMin("0.00") BigDecimal deliveryFee,
        @DecimalMin("0.00") BigDecimal minOrder,
        @Min(0) @Max(240) Integer etaMinMinutes,
        @Min(0) @Max(240) Integer etaMaxMinutes
) {}
