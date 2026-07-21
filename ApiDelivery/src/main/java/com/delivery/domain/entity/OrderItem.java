package com.delivery.domain.entity;

import com.delivery.domain.enums.PizzaBorder;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    /** Nome e preco copiados do produto no momento do pedido. */
    @Column(name = "product_name", nullable = false, length = 120)
    private String productName;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    /** Segundo sabor quando a pizza e meio a meio (nulo para pizza inteira). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "half_flavor_product_id")
    private Product halfFlavorProduct;

    /** Nome do segundo sabor copiado no momento do pedido. */
    @Column(name = "half_flavor_name", length = 120)
    private String halfFlavorName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PizzaBorder border = PizzaBorder.NONE;

    public BigDecimal totalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
