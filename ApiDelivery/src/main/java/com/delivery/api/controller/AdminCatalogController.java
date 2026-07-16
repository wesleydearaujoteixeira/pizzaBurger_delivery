package com.delivery.api.controller;

import com.delivery.application.dto.catalog.CategoryRequest;
import com.delivery.application.dto.catalog.CategoryResponse;
import com.delivery.application.dto.catalog.ProductRequest;
import com.delivery.application.dto.catalog.ProductResponse;
import com.delivery.application.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * Gestao do catalogo. Toda a rota /api/v1/admin/** ja exige ROLE_ADMIN
 * na SecurityFilterChain; o @PreAuthorize abaixo e defesa em profundidade.
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Catalogo", description = "Cadastro de categorias e produtos (somente ADMIN)")
public class AdminCatalogController {

    private final CatalogService catalogService;

    @Operation(summary = "Cadastra uma categoria",
            description = "Slug e opcional: quando ausente e gerado a partir do nome.")
    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request) {
        return catalogService.createCategory(request);
    }

    @Operation(summary = "Cadastra um produto com imagem opcional",
            description = "Multipart: parte 'data' com o JSON do produto (application/json) "
                    + "e parte 'image' com o arquivo (JPEG, PNG ou WebP, ate 5MB). "
                    + "A imagem fica salva no banco e e servida em GET /api/v1/products/{uuid}/image.")
    @PostMapping(value = "/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @RequestPart("data") @Valid ProductRequest data,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        return catalogService.createProduct(data, image);
    }

    @Operation(summary = "Remove um produto do cardapio (soft delete)")
    @DeleteMapping("/products/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable UUID uuid) {
        catalogService.deleteProduct(uuid);
    }
}
