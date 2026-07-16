package com.delivery.domain.repository;

import com.delivery.domain.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    Optional<ProductImage> findByProductUuidAndDeletedAtIsNull(UUID productUuid);

    Optional<ProductImage> findByProductIdAndDeletedAtIsNull(Long productId);
}
