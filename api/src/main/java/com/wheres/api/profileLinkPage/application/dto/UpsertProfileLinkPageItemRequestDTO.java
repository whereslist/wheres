package com.wheres.api.profileLinkPage.application.dto;

import com.wheres.api.profileLinkPage.domain.model.ProfileLinkEntityType;
import com.wheres.api.profileLinkPage.domain.model.ProfileLinkItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpsertProfileLinkPageItemRequestDTO(
        @NotNull ProfileLinkItemType type,
        @NotBlank @Size(max = 80) String label,
        @Size(max = 1000) String url,
        ProfileLinkEntityType entityType,
        @Size(max = 100) String entityAliasOrSlug,
        Integer position,
        Boolean isActive
) {
}
