package com.wheres.api.community.application.dto;

import com.wheres.api.community.domain.model.CommunityVisibility;
import com.wheres.api.shared.validation.annotation.ValidAlias;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateCommunityRequestDTO(
        @Size(min = 3, max = 30)
        @ValidAlias
        String aliasName,

        @Size(max = 60)
        String name,

        @Size(max = 150)
        String description,

        @Size(max = 1000)
        String about,

        @Size(max = 1000)
        String guidelines,

        @Size(max = 120)
        String locationHint,

        CommunityVisibility visibility,

        List<@Size(max = 40) String> tags
) {
}
