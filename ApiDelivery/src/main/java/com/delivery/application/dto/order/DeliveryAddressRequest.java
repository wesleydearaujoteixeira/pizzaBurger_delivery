package com.delivery.application.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DeliveryAddressRequest(
        @NotBlank @Size(max = 120) String street,
        @NotBlank @Size(max = 20) String number,
        @Size(max = 60) String complement,
        @NotBlank @Size(max = 80) String neighborhood,
        @NotBlank @Size(max = 80) String city
) {}
