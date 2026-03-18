package com.wheres.api.userLocation.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.userLocation.infrastructure.persistence.SpringDataUserGeolocationRepository;
import com.wheres.api.userLocation.infrastructure.persistence.UserGeolocationEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class UpdateUserGeolocationUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final SpringDataUserGeolocationRepository repository;

    public UpdateUserGeolocationUseCase(GetCurrentAccountUseCase getCurrentAccountUseCase,
                                        SpringDataUserGeolocationRepository repository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.repository = repository;
    }

    @Transactional
    public void execute(BigDecimal latitude, BigDecimal longitude) {
        var account = getCurrentAccountUseCase.execute();
        var entity = repository.findByAccountId(account.getId())
                .orElse(new UserGeolocationEntity());
        entity.setAccountId(account.getId());
        entity.setLatitude(latitude);
        entity.setLongitude(longitude);
        entity.setUpdatedAt(Instant.now());
        repository.save(entity);
    }
}
