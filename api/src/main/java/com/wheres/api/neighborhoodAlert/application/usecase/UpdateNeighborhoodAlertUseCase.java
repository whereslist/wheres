package com.wheres.api.neighborhoodAlert.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.neighborhoodAlert.application.dto.UpdateNeighborhoodAlertRequestDTO;
import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;
import com.wheres.api.neighborhoodAlert.infrastructure.mapper.NeighborhoodAlertMapper;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.NeighborhoodAlertEntity;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateNeighborhoodAlertUseCase {

    private final SpringDataNeighborhoodAlertRepository repository;
    private final NeighborhoodAlertMapper mapper;
    private final AccountGateway accountGateway;

    public UpdateNeighborhoodAlertUseCase(SpringDataNeighborhoodAlertRepository repository,
                                       NeighborhoodAlertMapper mapper,
                                       AccountGateway accountGateway) {
        this.repository = repository;
        this.mapper = mapper;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public NeighborhoodAlert execute(String slug, UpdateNeighborhoodAlertRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        NeighborhoodAlertEntity entity = repository.findBySlug(slug)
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
