package com.delivery.domain.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Foto de perfil enviada pelo usuario, persistida no banco. Tabela
 * propria para que as consultas de usuario nunca carreguem o blob.
 */
@Entity
@Table(name = "user_avatars")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAvatar extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Column(nullable = false)
    private byte[] data;
}
