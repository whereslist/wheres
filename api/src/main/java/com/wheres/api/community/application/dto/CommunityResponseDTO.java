package com.wheres.api.community.application.dto;

import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;
import com.wheres.api.community.domain.model.CommunityVisibility;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;

import java.time.Instant;
import java.util.List;

public record CommunityResponseDTO(
        String aliasName,
        ProfileDTO profile,
        String about,
        String guidelines,
        String locationHint,
        CommunityVisibility visibility,
        List<String> tags,
        boolean isFollowing,
        boolean isFavorite,
        long followersCount,
        long membersCount,
        CommunityMemberStatus viewerMembershipStatus,
        CommunityRole viewerRole,
        boolean canViewContent,
        long pendingRequestsCount,
        Instant createdAt
) {
}
