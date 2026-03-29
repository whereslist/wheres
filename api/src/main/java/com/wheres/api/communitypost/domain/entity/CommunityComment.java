package com.wheres.api.communitypost.domain.entity;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "postId"})
public class CommunityComment {

    private UUID id;
    private UUID postId;
    private UUID ownerAccountId;
    private Alias ownerAlias;
    private String content;
    private Instant createdAt;

    public CommunityComment(
            UUID id,
            UUID postId,
            UUID ownerAccountId,
            Alias ownerAlias,
            String content,
            Instant createdAt) {

        if (postId == null) throw new IllegalArgumentException("postId cannot be null");
        if (ownerAccountId == null) throw new IllegalArgumentException("ownerAccountId cannot be null");
        if (ownerAlias == null) throw new IllegalArgumentException("ownerAlias cannot be null");
        if (content == null || content.isBlank()) throw new IllegalArgumentException("content cannot be blank");

        this.id = id;
        this.postId = postId;
        this.ownerAccountId = ownerAccountId;
        this.ownerAlias = ownerAlias;
        this.content = content;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public String getOwnerAliasName() {
        return ownerAlias != null ? ownerAlias.getAliasName() : null;
    }

    public AliasType getOwnerAliasType() {
        return ownerAlias != null ? ownerAlias.getAliasType() : null;
    }
}
