package com.delivery.api.controller;

import com.delivery.application.dto.PageResponse;
import com.delivery.application.dto.order.OrderRequest;
import com.delivery.application.dto.order.OrderResponse;
import com.delivery.application.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/** Pedidos do usuario autenticado. Preco e sempre calculado no servidor. */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Criacao e acompanhamento de pedidos")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Cria um pedido com os itens do carrinho")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@AuthenticationPrincipal String userUuid,
                                @Valid @RequestBody OrderRequest request) {
        return orderService.create(UUID.fromString(userUuid), request);
    }

    @Operation(summary = "Lista os pedidos do usuario, mais recentes primeiro")
    @GetMapping
    public PageResponse<OrderResponse> mine(@AuthenticationPrincipal String userUuid,
                                            @PageableDefault(size = 10) Pageable pageable) {
        return orderService.listMine(UUID.fromString(userUuid), pageable);
    }

    @Operation(summary = "Detalhe de um pedido do usuario")
    @GetMapping("/{uuid}")
    public OrderResponse byUuid(@AuthenticationPrincipal String userUuid,
                                @PathVariable UUID uuid) {
        return orderService.getMine(UUID.fromString(userUuid), uuid);
    }
}
