package com.wheres.api.communitypost.domain.entity;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "slug", "communityId"})
public class CommunityPost {

    private UUID id;
    private String slug;
    private UUID communityId;
    private UUID authorAccountId;
    private Alias authorAlias;
    private String content;
    private boolean pinned;
    private Instant createdAt;
    private Instant updatedAt;
    private long commentCount;
    private long reactionCount;

    public void incrementCommentCount() { this.commentCount++; }
    public void decrementCommentCount() { if (this.commentCount > 0) this.commentCount--; }
    public void incrementReactionCount() { this.reactionCount++; }
    public void decrementReactionCount() { if (this.reactionCount > 0) this.reactionCount--; }

    public String getAuthorAliasName() {
        return authorAlias != null ? authorAlias.getAliasName() : null;
    }

    public AliasType getAuthorAliasType() {
        return authorAlias != null ? authorAlias.getAliasType() : null;
    }
}
