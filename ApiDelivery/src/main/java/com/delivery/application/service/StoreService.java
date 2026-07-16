package com.delivery.application.service;

import com.delivery.application.dto.store.StoreStatusResponse;
import com.delivery.application.dto.store.UpdateStoreStatusRequest;
import com.delivery.common.exception.BusinessException;
import com.delivery.domain.entity.StoreSettings;
import com.delivery.domain.repository.StoreSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreSettingsRepository storeSettingsRepository;

    /** Linha unica criada pela migration V9. */
    @Transactional(readOnly = true)
    public StoreSettings getSettings() {
        return storeSettingsRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException(
                        "store_settings vazio: verifique a migration V9"));
    }

    @Transactional(readOnly = true)
    public StoreStatusResponse getStatus() {
        return toResponse(getSettings());
    }

    @Transactional
    public StoreStatusResponse updateStatus(UpdateStoreStatusRequest request) {
        StoreSettings settings = getSettings();

        if (request.open() != null) settings.setOpen(request.open());
        if (request.deliveryFee() != null) settings.setDeliveryFee(request.deliveryFee());
        if (request.minOrder() != null) settings.setMinOrder(request.minOrder());
        if (request.etaMinMinutes() != null) settings.setEtaMinMinutes(request.etaMinMinutes());
        if (request.etaMaxMinutes() != null) settings.setEtaMaxMinutes(request.etaMaxMinutes());

        if (settings.getEtaMaxMinutes() < settings.getEtaMinMinutes()) {
            throw new BusinessException("Tempo maximo deve ser maior ou igual ao minimo",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }
        return toResponse(settings);
    }

    private StoreStatusResponse toResponse(StoreSettings s) {
        return new StoreStatusResponse(
                s.isOpen(), s.getDeliveryFee(), s.getMinOrder(),
                s.getEtaMinMinutes(), s.getEtaMaxMinutes());
    }
}
