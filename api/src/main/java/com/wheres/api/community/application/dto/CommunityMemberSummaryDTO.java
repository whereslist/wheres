package com.wheres.api.community.application.dto;

import java.time.Instant;
import java.util.UUID;

public record CommunityMemberSummaryDTO(
        UUID memberId,
        String aliasName,
        String name,
        String photoUrl,
        Instant requestedAt
) {
}
