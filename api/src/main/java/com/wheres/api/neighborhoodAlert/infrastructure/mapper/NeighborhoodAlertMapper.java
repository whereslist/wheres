package com.wheres.api.neighborhoodAlert.infrastructure.mapper;

import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.NeighborhoodAlertEntity;
import org.springframework.stereotype.Component;

@Component
public class NeighborhoodAlertMapper {

    public NeighborhoodAlert toDomain(NeighborhoodAlertEntity e) {
        return NeighborhoodAlert.builder()
                .id(e.getId())
                .slug(e.getSlug())
                .creatorAccountId(e.getCreatorAccountId())
                .type(e.getType())
                .category(e.getCategory())
                .description(e.getDescription())
                .photoUrl(e.getPhotoUrl())
                .latitude(e.getLatitude())
                .longitude(e.getLongitude())
                .locationLabel(e.getLocationLabel())
                .status(e.getStatus())
                .confirmCount(e.getConfirmCount())
                .dismissCount(e.getDismissCount())
                .expiresAt(e.getExpiresAt())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
