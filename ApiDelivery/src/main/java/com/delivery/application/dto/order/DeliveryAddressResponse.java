package com.delivery.application.dto.order;

public record DeliveryAddressResponse(
        String street,
        String number,
        String complement,
        String neighborhood,
        String city
) {}
