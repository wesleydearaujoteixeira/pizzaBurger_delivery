package com.delivery.domain.repository;

import com.delivery.domain.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByActiveTrueAndDeletedAtIsNullOrderByDisplayOrder();

    Optional<Category> findByUuidAndDeletedAtIsNull(UUID uuid);

    Optional<Category> findBySlugAndDeletedAtIsNull(String slug);

    // As colunas name/slug tem UNIQUE no banco (incluindo soft-deleted),
    // por isso a checagem ignora deleted_at.
    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlug(String slug);
}
