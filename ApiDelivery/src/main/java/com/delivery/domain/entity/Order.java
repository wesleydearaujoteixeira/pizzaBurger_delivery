package com.delivery.domain.entity;

import com.delivery.domain.enums.OrderStatus;
import com.delivery.domain.enums.PaymentMethod;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido com snapshot do endereco de entrega e dos precos no momento
 * da compra: alteracoes futuras no catalogo nao mudam pedidos passados.
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 10)
    private PaymentMethod paymentMethod;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "delivery_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal deliveryFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(nullable = false, length = 120)
    private String street;

    @Column(nullable = false, length = 20)
    private String number;

    @Column(length = 60)
    private String complement;

    @Column(nullable = false, length = 80)
    private String neighborhood;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(length = 300)
    private String note;

    /** Estimativa dada pelo admin ao confirmar o pedido. */
    @Column(name = "estimated_minutes")
    private Integer estimatedMinutes;

    @Column(name = "estimated_delivery_at")
    private Instant estimatedDeliveryAt;

    @Builder.Default
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public void addItem(OrderItem item) {
        item.setOrder(this);
        items.add(item);
    }
}
