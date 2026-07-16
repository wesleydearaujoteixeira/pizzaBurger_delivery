package com.delivery.application.dto.order;

import com.delivery.domain.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderRequest(
        @NotEmpty @Size(max = 30) List<@Valid OrderItemRequest> items,
        @NotNull PaymentMethod paymentMethod,
        @NotNull @Valid DeliveryAddressRequest address,
        @Size(max = 300) String note
) {}
