package com.wheres.api.communityAlert.application.usecase;

import com.wheres.api.communityAlert.domain.entity.CommunityAlert;
import com.wheres.api.communityAlert.infrastructure.mapper.CommunityAlertMapper;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GetCommunityAlertBySlugUseCase {

    private final SpringDataCommunityAlertRepository repository;
    private final CommunityAlertMapper mapper;

    public GetCommunityAlertBySlugUseCase(SpringDataCommunityAlertRepository repository,
                                          CommunityAlertMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public CommunityAlert execute(String slug) {
        return repository.findBySlug(slug)
                .map(mapper::toDomain)
                .orElseThrow(() -> new RecordNotFoundException("Alert not found: " + slug));
    }
}
