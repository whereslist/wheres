package com.wheres.api.channel.domain.entity;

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
public class Channel {

    private UUID id;
    private String slug;
    private UUID communityId;
    private String name;
    private String description;
    private int position;
    private boolean isDefault;
    private Instant createdAt;
    private Instant updatedAt;
}
