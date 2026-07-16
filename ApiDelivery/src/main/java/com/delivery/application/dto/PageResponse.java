package com.delivery.application.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Contrato estavel de paginacao da API. Serializar Page diretamente
 * e instavel entre versoes do Spring Data e quebraria o frontend.
 */
public record PageResponse<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int number
) {
    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber());

    }
}
