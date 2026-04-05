package com.wheres.api.profileLinkPage.application.dto;

import com.wheres.api.profileLinkPage.domain.model.ProfileLinkEntityType;
import com.wheres.api.profileLinkPage.domain.model.ProfileLinkItemType;

import java.util.UUID;

public record ProfileLinkPageItemResponseDTO(
        UUID id,
        ProfileLinkItemType type,
        String label,
        String url,
        ProfileLinkEntityType entityType,
        String entityAliasOrSlug,
        Integer position,
        boolean isActive,
        String destinationPath
) {
}
