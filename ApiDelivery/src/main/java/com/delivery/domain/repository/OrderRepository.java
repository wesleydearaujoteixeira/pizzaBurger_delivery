package com.delivery.domain.repository;

import com.delivery.domain.entity.Order;
import com.delivery.domain.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByUserUuidAndDeletedAtIsNullOrderByCreatedAtDesc(UUID userUuid, Pageable pageable);

    Optional<Order> findByUuidAndUserUuidAndDeletedAtIsNull(UUID uuid, UUID userUuid);

    List<Order> findByStatusInAndDeletedAtIsNull(Collection<OrderStatus> statuses);

    Page<Order> findByDeletedAtIsNullOrderByCreatedAtDesc(Pageable pageable);

    Page<Order> findByStatusAndDeletedAtIsNullOrderByCreatedAtDesc(OrderStatus status, Pageable pageable);

    Optional<Order> findByUuidAndDeletedAtIsNull(UUID uuid);
}
