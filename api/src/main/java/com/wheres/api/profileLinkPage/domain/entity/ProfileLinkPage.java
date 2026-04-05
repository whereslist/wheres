package com.wheres.api.profileLinkPage.domain.entity;

import com.wheres.api.alias.domain.entity.Alias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "title", "published"})
public class ProfileLinkPage implements Serializable {

    @Serial
    private static final long serialVersionUID = 4289526555271960898L;

    private UUID id;
    private Alias alias;
    private String title;
    private String subtitle;
    private boolean published;

    @Builder.Default
    private List<ProfileLinkPageItem> items = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
}
