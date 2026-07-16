package com.delivery.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "pizza_flavors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PizzaFlavor extends BaseEntity {

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @Column(nullable = false, length = 400)
    private String ingredients;

    /** Preco de referencia do sabor no tamanho base (fator 1.0). */
    @Column(name = "reference_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal referencePrice;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(nullable = false)
    private boolean active;
}
