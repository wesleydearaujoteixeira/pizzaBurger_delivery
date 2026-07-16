package com.delivery.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

/** Configuracao operacional da loja: linha unica editada pelo admin. */
@Entity
@Table(name = "store_settings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreSettings extends BaseEntity {

    @Column(nullable = false)
    private boolean open;

    @Column(name = "delivery_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal deliveryFee;

    @Column(name = "min_order", nullable = false, precision = 10, scale = 2)
    private BigDecimal minOrder;

    @Column(name = "eta_min_minutes", nullable = false)
    private int etaMinMinutes;

    @Column(name = "eta_max_minutes", nullable = false)
    private int etaMaxMinutes;
}
