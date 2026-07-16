package com.delivery.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/** Adicionais (bacon extra, catupiry, borda recheada...). */
@Entity
@Table(name = "additionals")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Additional extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** true = borda de pizza; false = adicional comum. */
    @Column(name = "is_crust", nullable = false)
    private boolean isCrust;

    @Column(nullable = false)
    private boolean active;
}
