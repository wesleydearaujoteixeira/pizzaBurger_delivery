package com.delivery.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;

/**
 * Cadastro pendente de verificacao de e-mail. A conta em users so e
 * criada apos a confirmacao do codigo; ate la ficam aqui apenas os
 * hashes da senha e do codigo — nunca os valores em texto claro.
 */
@Entity
@Table(name = "email_verifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerification extends BaseEntity {

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(nullable = false, length = 120)
    private String name;

    /** Hash BCrypt da senha escolhida no cadastro. */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    /** Hash BCrypt do codigo de 6 digitos enviado por e-mail. */
    @Column(name = "code_hash", nullable = false, length = 100)
    private String codeHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    /** Tentativas erradas de confirmacao do codigo atual. */
    @Column(nullable = false)
    private int attempts;

    /** Reenvios ja feitos para este cadastro pendente. */
    @Column(name = "resend_count", nullable = false)
    private int resendCount;

    @Column(name = "last_sent_at", nullable = false)
    private Instant lastSentAt;

    public boolean isExpired(Instant now) {
        return expiresAt.isBefore(now);
    }
}
