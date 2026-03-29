package com.wheres.api.topic.domain.entity;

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
@ToString(of = {"id", "slug", "channelId"})
public class Topic {

    private UUID id;
    private String slug;
    private UUID channelId;
    private UUID communityId;
    private UUID authorAccountId;
    private Alias authorAlias;
    private String title;
    private boolean pinned;
    private long messageCount;
    private Instant lastActivityAt;
    private Instant createdAt;
    private Instant updatedAt;

    public void incrementMessageCount() { this.messageCount++; this.lastActivityAt = Instant.now(); }

    public String getAuthorAliasName() {
        return authorAlias != null ? authorAlias.getAliasName() : null;
    }

    public AliasType getAuthorAliasType() {
        return authorAlias != null ? authorAlias.getAliasType() : null;
    }
}
