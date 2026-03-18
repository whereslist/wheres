package com.wheres.api.communityAlert.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.communityAlert.application.dto.UpdateCommunityAlertRequestDTO;
import com.wheres.api.communityAlert.domain.entity.CommunityAlert;
import com.wheres.api.communityAlert.infrastructure.mapper.CommunityAlertMapper;
import com.wheres.api.communityAlert.infrastructure.persistence.CommunityAlertEntity;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateCommunityAlertUseCase {

    private final SpringDataCommunityAlertRepository repository;
    private final CommunityAlertMapper mapper;
    private final AccountGateway accountGateway;

    public UpdateCommunityAlertUseCase(SpringDataCommunityAlertRepository repository,
                                       CommunityAlertMapper mapper,
                                       AccountGateway accountGateway) {
        this.repository = repository;
        this.mapper = mapper;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public CommunityAlert execute(String slug, UpdateCommunityAlertRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        CommunityAlertEntity entity = repository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!entity.getCreatorAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        entity.setDescription(dto.description());
        entity.setLocationLabel(dto.locationLabel());
        if (dto.latitude() != null) entity.setLatitude(dto.latitude());
        if (dto.longitude() != null) entity.setLongitude(dto.longitude());

        return mapper.toDomain(repository.save(entity));
    }
}
