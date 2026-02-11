package com.wheres.api.person.application.dto;

import com.wheres.api.shared.feature.application.dto.ProfileDTO;

import java.time.LocalDate;

public record PersonProfileResponseDTO(
        ProfileDTO profile,
        String aliasName,
        LocalDate createdAt,
        boolean isFollowing,
        boolean isFavorite,
        long followersCount,
        long followingCount
) {
}
