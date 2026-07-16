package com.delivery.application.service;

import com.delivery.domain.repository.EmailVerificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Remove cadastros pendentes cujo codigo ja expirou, para a tabela nao
 * acumular dados pessoais (nome/e-mail) de cadastros abandonados.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailVerificationCleanup {

    private final EmailVerificationRepository verificationRepository;

    @Scheduled(fixedDelayString = "PT30M", initialDelayString = "PT5M")
    @Transactional
    public void purgeExpired() {
        int removed = verificationRepository.deleteAllExpiredBefore(Instant.now());
        if (removed > 0) {
            log.info("Removidos {} cadastros pendentes expirados", removed);
        }
    }
}
