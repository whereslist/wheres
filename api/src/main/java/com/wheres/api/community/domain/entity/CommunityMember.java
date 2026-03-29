package com.wheres.api.community.domain.entity;

import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class CommunityMember {
    private UUID id;
    private UUID communityId;
    private UUID accountId;
    private CommunityRole role;
    private CommunityMemberStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
