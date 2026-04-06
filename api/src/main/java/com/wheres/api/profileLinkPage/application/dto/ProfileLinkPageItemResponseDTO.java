package com.wheres.api.profileLinkPage.application.dto;

import com.wheres.api.profileLinkPage.domain.model.ProfileLinkEntityType;
import com.wheres.api.profileLinkPage.domain.model.ProfileLinkItemType;

public record ProfileLinkPageItemResponseDTO(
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
