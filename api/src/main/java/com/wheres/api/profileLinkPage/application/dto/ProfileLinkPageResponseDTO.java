package com.wheres.api.profileLinkPage.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProfileLinkPageResponseDTO(
        UUID id,
        String aliasName,
        String title,
        String subtitle,
        boolean isPublished,
        List<ProfileLinkPageItemResponseDTO> items,
        Instant updatedAt
) {
}
