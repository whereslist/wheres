package com.wheres.api.communityAlert.infrastructure.presenter;

import com.wheres.api.communityAlert.application.dto.CommunityAlertResponseDTO;
import com.wheres.api.communityAlert.domain.entity.CommunityAlert;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class CommunityAlertPresenter {

    private final StorageGateway storageGateway;

    public CommunityAlertPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public CommunityAlertResponseDTO toResponseDTO(CommunityAlert alert, String userVote, boolean isOwner) {
        return new CommunityAlertResponseDTO(
                alert.getId(),
                alert.getSlug(),
                alert.getType() != null ? alert.getType().name() : null,
                alert.getCategory() != null ? alert.getCategory().name() : null,
                alert.getDescription(),
                secureUrl(alert.getPhotoUrl()),
                alert.getLatitude(),
                alert.getLongitude(),
                alert.getLocationLabel(),
                alert.getStatus() != null ? alert.getStatus().name() : null,
                alert.getConfirmCount(),
                alert.getDismissCount(),
                alert.getExpiresAt(),
                alert.getCreatedAt(),
                userVote,
                isOwner
        );
    }

    public CommunityAlertResponseDTO toResponseDTO(CommunityAlert alert) {
        return toResponseDTO(alert, null, false);
    }

    public List<CommunityAlertResponseDTO> toResponseDTOs(List<CommunityAlert> alerts) {
        return alerts.stream().map(this::toResponseDTO).toList();
    }

    public String secureUrl(String rawPath) {
        return rawPath != null ? storageGateway.generateTemporaryAccessUrl(rawPath, Duration.ofMinutes(5)) : null;
    }
}
