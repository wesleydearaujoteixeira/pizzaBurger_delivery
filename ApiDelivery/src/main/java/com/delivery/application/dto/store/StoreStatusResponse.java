package com.delivery.application.dto.store;

import java.math.BigDecimal;

public record StoreStatusResponse(
        boolean open,
        BigDecimal deliveryFee,
        BigDecimal minOrder,
        int etaMinMinutes,
        int etaMaxMinutes
) {}
