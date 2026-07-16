package com.delivery.api.controller;

import com.delivery.application.dto.PageResponse;
import com.delivery.application.dto.catalog.CategoryResponse;
import com.delivery.application.dto.catalog.ProductResponse;
import com.delivery.application.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return catalogService.listActiveCategories();
    }

    @GetMapping("/products")
    public PageResponse<ProductResponse> products(
            @RequestParam(required = false) String category,
            @PageableDefault(size = 20) Pageable pageable) {
        return catalogService.listProducts(category, pageable);
    }

    @Operation(summary = "Imagem do produto armazenada no banco")
    @GetMapping("/products/{uuid}/image")
    public ResponseEntity<byte[]> productImage(@PathVariable UUID uuid) {
        CatalogService.ProductImageData image = catalogService.getProductImage(uuid);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(image.data());
    }
}
