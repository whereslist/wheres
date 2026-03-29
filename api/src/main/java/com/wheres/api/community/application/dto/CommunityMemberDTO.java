package com.wheres.api.community.application.dto;

import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;

import java.time.Instant;
import java.util.UUID;

public record CommunityMemberDTO(
        UUID memberId,
        String aliasName,
        String name,
        String photoUrl,
        CommunityRole role,
        CommunityMemberStatus status,
        Instant joinedAt
) {
}
