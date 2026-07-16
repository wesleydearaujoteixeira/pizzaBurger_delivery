package com.delivery.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "pizza_sizes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PizzaSize extends BaseEntity {

    @Column(nullable = false, length = 40)
    private String name; // Broto, Media, Grande, Familia

    @Column(nullable = false)
    private int slices;

    @Column(name = "max_flavors", nullable = false)
    private int maxFlavors;

    /** Multiplicador sobre o preco do sabor (ex.: Grande = 1.0, Broto = 0.6). */
    @Column(name = "price_factor", nullable = false, precision = 4, scale = 2)
    private BigDecimal priceFactor;

    @Column(nullable = false)
    private boolean active;
}
