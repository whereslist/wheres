package com.wheres.api.neighborhoodAlert.application.dto;

import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record NeighborhoodAlertResponseDTO(
        UUID id,
        String slug,
        String type,
        String category,
        String description,
        String photoUrl,
        BigDecimal latitude,
        BigDecimal longitude,
        String locationLabel,
        String status,
        int confirmCount,
        int dismissCount,
        Instant expiresAt,
        Instant createdAt,
        String userVote,   // "CONFIRM", "DISMISS", or null if not voted / not authenticated
        boolean isOwner    // true if the authenticated user is the creator
) {
    public static NeighborhoodAlertResponseDTO from(NeighborhoodAlert alert) {
        return from(alert, null, false);
    }

    public static NeighborhoodAlertResponseDTO from(NeighborhoodAlert alert, String userVote) {
        return from(alert, userVote, false);
    }

    public static NeighborhoodAlertResponseDTO from(NeighborhoodAlert alert, String userVote, boolean isOwner) {
        return new NeighborhoodAlertResponseDTO(
                alert.getId(),
                alert.getSlug(),
                alert.getType() != null ? alert.getType().name() : null,
                alert.getCategory() != null ? alert.getCategory().name() : null,
                alert.getDescription(),
                alert.getPhotoUrl(),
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
}
