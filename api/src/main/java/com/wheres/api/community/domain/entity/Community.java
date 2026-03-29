package com.wheres.api.community.domain.entity;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.community.domain.model.CommunityVisibility;
import com.wheres.api.shared.feature.domain.entity.Profile;
import lombok.*;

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
@ToString(of = "id")
public class Community {
    private UUID id;
    private UUID ownerAccountId;
    private Profile profile;
    private Alias alias;
    private String about;
    private String guidelines;
    private String locationHint;
    private CommunityVisibility visibility;

    @Builder.Default
    private List<String> tags = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;

    public String getAliasName() {
        return alias != null ? alias.getAliasName() : null;
    }

    public void setAliasName(String aliasName) {
        if (alias == null) {
            alias = new Alias();
        }
        alias.setAliasName(aliasName);
    }

    public String getName() {
        return profile != null ? profile.getName() : null;
    }

    public void setName(String name) {
        if (profile == null) {
            profile = new Profile();
        }
        profile.setName(name);
    }

    public String getDescription() {
        return profile != null ? profile.getDescription() : null;
    }

    public void setDescription(String description) {
        if (profile == null) {
            profile = new Profile();
        }
        profile.setDescription(description);
    }

    public String getPhotoUrl() {
        return profile != null ? profile.getPhotoUrl() : null;
    }

    public void setPhotoUrl(String photoUrl) {
        if (profile == null) {
            profile = new Profile();
        }
        profile.setPhotoUrl(photoUrl);
    }
}
