package com.wheres.api.communitypost.domain.entity;

import com.wheres.api.communitypost.domain.model.CommunityReactionType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "postId", "reactionType"})
public class CommunityReaction {

    private UUID id;
    private UUID postId;
    private UUID ownerAccountId;
    private CommunityReactionType reactionType;
    private Instant createdAt;

    public CommunityReaction(
            UUID id,
            UUID postId,
            UUID ownerAccountId,
            CommunityReactionType reactionType,
            Instant createdAt) {

        if (postId == null) throw new IllegalArgumentException("postId cannot be null");
        if (ownerAccountId == null) throw new IllegalArgumentException("ownerAccountId cannot be null");

        this.id = id;
        this.postId = postId;
        this.ownerAccountId = ownerAccountId;
        this.reactionType = reactionType != null ? reactionType : CommunityReactionType.LIKE;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }
}
