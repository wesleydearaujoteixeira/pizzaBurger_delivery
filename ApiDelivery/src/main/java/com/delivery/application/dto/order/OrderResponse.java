package com.delivery.application.dto.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID uuid,
        String status,
        String paymentMethod,
        BigDecimal subtotal,
        BigDecimal deliveryFee,
        BigDecimal total,
        DeliveryAddressResponse address,
        String note,
        Instant createdAt,
        String customerName,
        Integer estimatedMinutes,
        Instant estimatedDeliveryAt,
        List<OrderItemResponse> items
) {}
