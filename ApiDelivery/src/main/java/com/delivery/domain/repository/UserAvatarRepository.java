package com.delivery.domain.repository;

import com.delivery.domain.entity.UserAvatar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserAvatarRepository extends JpaRepository<UserAvatar, Long> {

    Optional<UserAvatar> findByUserId(Long userId);

    Optional<UserAvatar> findByUserUuidAndDeletedAtIsNull(UUID userUuid);

    void deleteByUserId(Long userId);
}
