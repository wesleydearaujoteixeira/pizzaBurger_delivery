package com.delivery.domain.repository;

import com.delivery.domain.entity.PizzaSize;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PizzaSizeRepository extends JpaRepository<PizzaSize, Long> {
    List<PizzaSize> findByActiveTrueAndDeletedAtIsNull();
}
