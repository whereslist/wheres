package com.wheres.api.community.application.dto;

import com.wheres.api.community.domain.model.CommunityVisibility;

public record CommunitySummaryDTO(
        String aliasName,
        String name,
        String photoUrl,
        CommunityVisibility visibility
) {
}
