package com.wheres.api.communityAlert.infrastructure.mapper;

import com.wheres.api.communityAlert.domain.entity.CommunityAlert;
import com.wheres.api.communityAlert.infrastructure.persistence.CommunityAlertEntity;
import org.springframework.stereotype.Component;

@Component
public class CommunityAlertMapper {

    public CommunityAlert toDomain(CommunityAlertEntity e) {
        return CommunityAlert.builder()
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
