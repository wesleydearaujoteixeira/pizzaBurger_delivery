package com.delivery.domain.repository;

import com.delivery.domain.entity.PizzaFlavor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PizzaFlavorRepository extends JpaRepository<PizzaFlavor, Long> {
    List<PizzaFlavor> findByActiveTrueAndDeletedAtIsNull();
}
