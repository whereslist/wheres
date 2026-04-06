package com.wheres.api.profileLinkPage.application.dto;

import java.time.Instant;
import java.util.List;

public record ProfileLinkPageResponseDTO(
        String aliasName,
        String title,
        String subtitle,
        boolean isPublished,
        List<ProfileLinkPageItemResponseDTO> items,
        Instant updatedAt
) {
}
