package com.wheres.api.communityAlert.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.communityAlert.application.dto.CreateCommunityAlertRequestDTO;
import com.wheres.api.communityAlert.domain.entity.CommunityAlert;
import com.wheres.api.communityAlert.domain.model.AlertTtl;
import com.wheres.api.communityAlert.domain.model.AlertStatus;
import com.wheres.api.communityAlert.infrastructure.mapper.CommunityAlertMapper;
import com.wheres.api.communityAlert.infrastructure.persistence.CommunityAlertEntity;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class CreateCommunityAlertUseCase {

    private final SpringDataCommunityAlertRepository repository;
    private final CommunityAlertMapper mapper;
    private final AccountGateway accountGateway;

    public CreateCommunityAlertUseCase(SpringDataCommunityAlertRepository repository,
                                       CommunityAlertMapper mapper,
                                       AccountGateway accountGateway) {
        this.repository = repository;
        this.mapper = mapper;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public CommunityAlert execute(CreateCommunityAlertRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Instant now = Instant.now();
        Duration ttl = AlertTtl.forType(dto.type());

        CommunityAlertEntity entity = new CommunityAlertEntity();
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
