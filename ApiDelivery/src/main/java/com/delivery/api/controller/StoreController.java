package com.delivery.api.controller;

import com.delivery.application.dto.store.StoreStatusResponse;
import com.delivery.application.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @Operation(summary = "Status publico da loja",
            description = "Aberto/fechado, taxa de entrega, pedido minimo e tempo estimado.")
    @GetMapping("/status")
    public StoreStatusResponse status() {
        return storeService.getStatus();
    }
}
