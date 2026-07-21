package com.delivery.application.service;

import com.delivery.application.dto.PageResponse;
import com.delivery.application.dto.order.*;
import com.delivery.common.exception.BusinessException;
import com.delivery.common.exception.ResourceNotFoundException;
import com.delivery.domain.entity.Order;
import com.delivery.domain.entity.OrderItem;
import com.delivery.domain.entity.Product;
import com.delivery.domain.entity.StoreSettings;
import com.delivery.domain.entity.User;
import com.delivery.domain.enums.OrderStatus;
import com.delivery.domain.enums.PizzaBorder;
import com.delivery.domain.enums.ProductType;
import com.delivery.domain.repository.OrderRepository;
import com.delivery.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserService userService;
    private final StoreService storeService;

    @Transactional
    public OrderResponse create(UUID userUuid, OrderRequest request) {
        StoreSettings store = storeService.getSettings();
        if (!store.isOpen()) {
            throw new BusinessException("A loja esta fechada no momento",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }

        User user = userService.findByUuid(userUuid);

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.RECEIVED)
                .paymentMethod(request.paymentMethod())
                .street(request.address().street().trim())
                .number(request.address().number().trim())
                .complement(trimOrNull(request.address().complement()))
                .neighborhood(request.address().neighborhood().trim())
                .city(request.address().city().trim())
                .note(trimOrNull(request.note()))
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequest item : request.items()) {
            Product product = productRepository.findByUuidAndDeletedAtIsNull(item.productUuid())
                    .filter(Product::isActive)
                    .orElseThrow(() -> new BusinessException(
                            "Produto indisponivel no cardapio", HttpStatus.UNPROCESSABLE_ENTITY));

            PizzaBorder border = (item.border() == null) ? PizzaBorder.NONE : item.border();
            Product halfFlavor = resolveHalfFlavor(product, item, border);

            // Meio a meio segue a regra classica de pizzaria: vale o preco do sabor mais caro.
            // A borda recheada e um acrescimo fixo por pizza.
            BigDecimal unitPrice = product.getBasePrice();
            if (halfFlavor != null) {
                unitPrice = unitPrice.max(halfFlavor.getBasePrice());
            }
            unitPrice = unitPrice.add(border.getPrice());

            order.addItem(OrderItem.builder()
                    .product(product)
                    .productName(product.getName())
                    .halfFlavorProduct(halfFlavor)
                    .halfFlavorName(halfFlavor != null ? halfFlavor.getName() : null)
                    .border(border)
                    .unitPrice(unitPrice)
                    .quantity(item.quantity())
                    .build());
            subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(item.quantity())));
        }

        if (subtotal.compareTo(store.getMinOrder()) < 0) {
            throw new BusinessException(
                    "Pedido minimo de R$ " + store.getMinOrder() + " (sem contar a entrega)",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }

        order.setSubtotal(subtotal);
        order.setDeliveryFee(store.getDeliveryFee());
        order.setTotal(subtotal.add(store.getDeliveryFee()));

        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> listMine(UUID userUuid, Pageable pageable) {
        return PageResponse.of(
                orderRepository.findByUserUuidAndDeletedAtIsNullOrderByCreatedAtDesc(userUuid, pageable)
                        .map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public OrderResponse getMine(UUID userUuid, UUID orderUuid) {
        return orderRepository.findByUuidAndUserUuidAndDeletedAtIsNull(orderUuid, userUuid)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido"));
    }

    /**
     * Transicoes que dependem de acao humana do admin. As demais etapas
     * (cozinha e entrega) avancam pelo OrderStatusSimulator.
     */
    private static final Map<OrderStatus, Set<OrderStatus>> MANUAL_TRANSITIONS = Map.of(
            OrderStatus.RECEIVED, EnumSet.of(OrderStatus.PREPARING, OrderStatus.CANCELLED),
            OrderStatus.READY, EnumSet.of(OrderStatus.OUT_FOR_DELIVERY));

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> listAll(OrderStatus status, Pageable pageable) {
        Page<Order> page = (status == null)
                ? orderRepository.findByDeletedAtIsNullOrderByCreatedAtDesc(pageable)
                : orderRepository.findByStatusAndDeletedAtIsNullOrderByCreatedAtDesc(status, pageable);
        return PageResponse.of(page.map(this::toResponse));
    }

    @Transactional
    public OrderResponse updateStatus(UUID orderUuid, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findByUuidAndDeletedAtIsNull(orderUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido"));

        Set<OrderStatus> allowed = MANUAL_TRANSITIONS.getOrDefault(order.getStatus(), Set.of());
        if (!allowed.contains(request.status())) {
            throw new BusinessException(
                    "Transicao invalida: " + order.getStatus() + " -> " + request.status(),
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }

        if (request.status() == OrderStatus.PREPARING) {
            if (request.estimatedMinutes() == null) {
                throw new BusinessException(
                        "Informe a estimativa de entrega ao confirmar o pedido",
                        HttpStatus.UNPROCESSABLE_ENTITY);
            }
            order.setEstimatedMinutes(request.estimatedMinutes());
            order.setEstimatedDeliveryAt(
                    Instant.now().plus(Duration.ofMinutes(request.estimatedMinutes())));
        }

        order.setStatus(request.status());
        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getUuid(),
                order.getStatus().name(),
                order.getPaymentMethod().name(),
                order.getSubtotal(),
                order.getDeliveryFee(),
                order.getTotal(),
                new DeliveryAddressResponse(
                        order.getStreet(), order.getNumber(), order.getComplement(),
                        order.getNeighborhood(), order.getCity()),
                order.getNote(),
                order.getCreatedAt(),
                order.getUser().getName(),
                order.getEstimatedMinutes(),
                order.getEstimatedDeliveryAt(),
                order.getItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.getProduct().getUuid(),
                                item.getProductName(),
                                item.getProduct().getImageUrl(),
                                item.getUnitPrice(),
                                item.getQuantity(),
                                item.totalPrice(),
                                item.getHalfFlavorName(),
                                item.getBorder().name()))
                        .toList());
    }

    /**
     * Valida a personalizacao de pizza: borda e meio a meio so valem para
     * produtos do tipo PIZZA, e o segundo sabor deve ser uma pizza ativa
     * diferente da primeira.
     */
    private Product resolveHalfFlavor(Product product, OrderItemRequest item, PizzaBorder border) {
        boolean isPizza = product.getType() == ProductType.PIZZA;

        if (border != PizzaBorder.NONE && !isPizza) {
            throw new BusinessException(
                    "Borda recheada so esta disponivel para pizzas",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (item.halfFlavorUuid() == null) {
            return null;
        }
        if (!isPizza) {
            throw new BusinessException(
                    "Meio a meio so esta disponivel para pizzas",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (item.halfFlavorUuid().equals(item.productUuid())) {
            throw new BusinessException(
                    "Escolha dois sabores diferentes para a pizza meio a meio",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }
        return productRepository.findByUuidAndDeletedAtIsNull(item.halfFlavorUuid())
                .filter(Product::isActive)
                .filter(p -> p.getType() == ProductType.PIZZA)
                .orElseThrow(() -> new BusinessException(
                        "Sabor indisponivel no cardapio", HttpStatus.UNPROCESSABLE_ENTITY));
    }

    private static String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
