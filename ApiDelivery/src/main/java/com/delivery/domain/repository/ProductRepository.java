package com.delivery.domain.repository;

import com.delivery.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByActiveTrueAndDeletedAtIsNull(Pageable pageable);

    Page<Product> findByCategorySlugAndActiveTrueAndDeletedAtIsNull(String slug, Pageable pageable);

    Optional<Product> findByUuidAndDeletedAtIsNull(UUID uuid);
}
