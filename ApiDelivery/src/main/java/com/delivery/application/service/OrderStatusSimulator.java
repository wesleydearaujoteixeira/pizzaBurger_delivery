package com.delivery.application.service;

import com.delivery.domain.entity.Order;
import com.delivery.domain.enums.OrderStatus;
import com.delivery.domain.repository.OrderRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;

/**
 * Simulador de cozinha e entregador para demonstracao: avanca
 * PREPARING -> OVEN -> READY e OUT_FOR_DELIVERY -> DELIVERED no ritmo de
 * app.order-simulator.step-minutes (padrao 15min, como uma entrega real).
 * RECEIVED e READY nao avancam sozinhos: dependem do admin confirmar o
 * recebimento e o despacho (AdminOrderController). Desative com
 * app.order-simulator.enabled=false quando houver operacao real.
 */
@Slf4j
@Component
@ConditionalOnProperty(value = "app.order-simulator.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class OrderStatusSimulator {

    private static final EnumSet<OrderStatus> IN_PROGRESS =
            EnumSet.of(OrderStatus.PREPARING, OrderStatus.OVEN, OrderStatus.OUT_FOR_DELIVERY);

    private final OrderRepository orderRepository;

    @Value("${app.order-simulator.step-minutes:15}")
    private long stepMinutes;

    @PostConstruct
    void logConfig() {
        log.info("Simulador de pedidos ativo: {} minuto(s) por etapa", stepMinutes);
    }

    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void advanceOrders() {
        Instant cutoff = Instant.now().minus(Duration.ofMinutes(stepMinutes));
        orderRepository.findByStatusInAndDeletedAtIsNull(IN_PROGRESS).stream()
                .filter(order -> order.getUpdatedAt().isBefore(cutoff))
                .forEach(this::advance);
    }

    private void advance(Order order) {
        OrderStatus[] all = OrderStatus.values();
        order.setStatus(all[order.getStatus().ordinal() + 1]);
    }
}
