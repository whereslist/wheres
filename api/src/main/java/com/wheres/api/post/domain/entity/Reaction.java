package com.wheres.api.post.domain.entity;

import com.wheres.api.post.domain.model.ReactionType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "postId", "reactionType"})
public class Reaction {

    private UUID id;
    private UUID postId;
    private UUID ownerAccountId;
    private ReactionType reactionType;
    private Instant createdAt;

    public Reaction(
            UUID id,
            UUID postId,
            UUID ownerAccountId,
            ReactionType reactionType,
            Instant createdAt) {

        if (postId == null) throw new IllegalArgumentException("postId cannot be null");
        if (ownerAccountId == null) throw new IllegalArgumentException("ownerAccountId cannot be null");

        this.id = id;
        this.postId = postId;
        this.ownerAccountId = ownerAccountId;
        this.reactionType = reactionType != null ? reactionType : ReactionType.LIKE;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }
}
