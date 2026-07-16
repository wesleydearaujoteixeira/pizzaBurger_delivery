package com.delivery.api.controller;

import com.delivery.application.dto.PageResponse;
import com.delivery.application.dto.order.OrderResponse;
import com.delivery.application.dto.order.UpdateOrderStatusRequest;
import com.delivery.application.service.OrderService;
import com.delivery.domain.enums.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Gestao operacional dos pedidos. O admin confirma o recebimento
 * (RECEIVED -> PREPARING, com estimativa de entrega) e o despacho
 * (READY -> OUT_FOR_DELIVERY); cozinha e entrega avancam sozinhas.
 */
@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Pedidos", description = "Confirmacao e despacho de pedidos (somente ADMIN)")
public class AdminOrderController {

    private final OrderService orderService;

    @Operation(summary = "Lista todos os pedidos, mais recentes primeiro")
    @GetMapping
    public PageResponse<OrderResponse> list(
            @RequestParam(required = false) OrderStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return orderService.listAll(status, pageable);
    }

    @Operation(summary = "Confirma, recusa ou despacha um pedido",
            description = "Transicoes permitidas: RECEIVED -> PREPARING (exige estimatedMinutes) "
                    + "ou CANCELLED; READY -> OUT_FOR_DELIVERY.")
    @PatchMapping("/{uuid}/status")
    public OrderResponse updateStatus(@PathVariable UUID uuid,
                                      @Valid @RequestBody UpdateOrderStatusRequest request) {
        return orderService.updateStatus(uuid, request);
    }
}
