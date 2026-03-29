package com.wheres.api.community.application.dto;

import com.wheres.api.community.domain.model.CommunityRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequestDTO(
        @NotNull CommunityRole role
) {
}
