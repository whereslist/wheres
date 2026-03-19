package com.wheres.api.neighborhoodAlert.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.neighborhoodAlert.application.dto.CreateNeighborhoodAlertRequestDTO;
import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;
import com.wheres.api.neighborhoodAlert.domain.model.AlertTtl;
import com.wheres.api.neighborhoodAlert.domain.model.AlertStatus;
import com.wheres.api.neighborhoodAlert.infrastructure.mapper.NeighborhoodAlertMapper;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.NeighborhoodAlertEntity;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class CreateNeighborhoodAlertUseCase {

    private final SpringDataNeighborhoodAlertRepository repository;
    private final NeighborhoodAlertMapper mapper;
    private final AccountGateway accountGateway;

    public CreateNeighborhoodAlertUseCase(SpringDataNeighborhoodAlertRepository repository,
                                       NeighborhoodAlertMapper mapper,
                                       AccountGateway accountGateway) {
        this.repository = repository;
        this.mapper = mapper;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public NeighborhoodAlert execute(CreateNeighborhoodAlertRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Instant now = Instant.now();
        Duration ttl = AlertTtl.forType(dto.type());

        NeighborhoodAlertEntity entity = new NeighborhoodAlertEntity();
        entity.setCreatorAccountId(accountId);
        entity.setType(dto.type());
        entity.setCategory(AlertTtl.categoryFor(dto.type()));
        entity.setDescription(dto.description());
        entity.setPhotoUrl(dto.photoUrl());
        entity.setLatitude(dto.latitude());
        entity.setLongitude(dto.longitude());
        entity.setLocationLabel(dto.locationLabel());
        entity.setStatus(AlertStatus.ACTIVE);
        entity.setConfirmCount(0);
        entity.setDismissCount(0);
        entity.setCreatedAt(now);
        entity.setExpiresAt(now.plus(ttl));
        entity.setSlug(generateSlug(dto.type().name(), UUID.randomUUID().toString().substring(0, 6)));

        return mapper.toDomain(repository.save(entity));
    }

    private String generateSlug(String type, String suffix) {
        String base = type.toLowerCase().replace('_', '-');
        return base + "-" + suffix;
    }
}
