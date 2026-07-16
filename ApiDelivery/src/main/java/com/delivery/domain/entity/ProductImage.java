package com.delivery.domain.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Imagem do produto persistida no banco. Fica em tabela propria para que
 * as listagens de produtos nunca carreguem o blob junto.
 */
@Entity
@Table(name = "product_images")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductImage extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", unique = true)
    private Product product;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Column(nullable = false)
    private byte[] data;
}
