package com.wheres.api.neighborhoodAlert.infrastructure.presenter;

import com.wheres.api.neighborhoodAlert.application.dto.NeighborhoodAlertResponseDTO;
import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class NeighborhoodAlertPresenter {

    private final StorageGateway storageGateway;

    public NeighborhoodAlertPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public NeighborhoodAlertResponseDTO toResponseDTO(NeighborhoodAlert alert, String userVote, boolean isOwner) {
        return new NeighborhoodAlertResponseDTO(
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

    public NeighborhoodAlertResponseDTO toResponseDTO(NeighborhoodAlert alert) {
        return toResponseDTO(alert, null, false);
    }

    public List<NeighborhoodAlertResponseDTO> toResponseDTOs(List<NeighborhoodAlert> alerts) {
        return alerts.stream().map(this::toResponseDTO).toList();
    }

    public String secureUrl(String rawPath) {
        return rawPath != null ? storageGateway.generateTemporaryAccessUrl(rawPath, Duration.ofMinutes(5)) : null;
    }
}
