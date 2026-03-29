package com.wheres.api.message.domain.entity;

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
@ToString(of = {"id", "topicId"})
public class Message {

    private UUID id;
    private UUID topicId;
    private UUID authorAccountId;
    private Alias authorAlias;
    private String content;
    private Instant createdAt;

    public String getAuthorAliasName() {
        return authorAlias != null ? authorAlias.getAliasName() : null;
    }

    public AliasType getAuthorAliasType() {
        return authorAlias != null ? authorAlias.getAliasType() : null;
    }
}
