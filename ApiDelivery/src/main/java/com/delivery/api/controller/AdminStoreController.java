package com.delivery.api.controller;

import com.delivery.application.dto.store.StoreStatusResponse;
import com.delivery.application.dto.store.UpdateStoreStatusRequest;
import com.delivery.application.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/store")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Loja", description = "Abrir/fechar a loja e editar taxa, minimo e tempo (somente ADMIN)")
public class AdminStoreController {

    private final StoreService storeService;

    @Operation(summary = "Atualiza o status da loja (parcial: envie so o que mudou)")
    @PatchMapping("/status")
    public StoreStatusResponse updateStatus(@Valid @RequestBody UpdateStoreStatusRequest request) {
        return storeService.updateStatus(request);
    }
}
