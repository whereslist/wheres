package com.wheres.api.neighborhoodAlert.application.usecase;

import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;
import com.wheres.api.neighborhoodAlert.infrastructure.mapper.NeighborhoodAlertMapper;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GetNeighborhoodAlertBySlugUseCase {

    private final SpringDataNeighborhoodAlertRepository repository;
    private final NeighborhoodAlertMapper mapper;

    public GetNeighborhoodAlertBySlugUseCase(SpringDataNeighborhoodAlertRepository repository,
                                          NeighborhoodAlertMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public NeighborhoodAlert execute(String slug) {
        return repository.findBySlug(slug)
                .map(mapper::toDomain)
                .orElseThrow(() -> new RecordNotFoundException("Alert not found: " + slug));
    }
}
