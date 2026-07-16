package com.delivery.domain.repository;

import com.delivery.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUuid(UUID uuid);

    /** Contas excluidas (soft delete) nao aparecem para o proprio app. */
    Optional<User> findByUuidAndDeletedAtIsNull(UUID uuid);

    boolean existsByEmail(String email);
}
