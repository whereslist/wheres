package com.wheres.api.person.domain.entity;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.shared.feature.domain.entity.Profile;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Person implements Serializable {
    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = -7743987892433662397L;
    private UUID id;
    private Profile profile = new Profile();
    private Alias alias = new Alias();
    private Account account;
    private UUID accountId;  // Used for follow queries (followerId = accountId)
    private LocalDate createdAt;
    private LocalDate expiresAt;

    public String getDescription() {
        return this.profile.getDescription();
    }

    public void setDescription(String description) {
        this.profile.setDescription(description);
    }

    public String getName() {
        return this.profile.getName();
    }

    public void setName(String name) {
        this.profile.setName(name);
    }

    public String getPhotoUrl() {
        return this.profile.getPhotoUrl();
    }

    public void setPhotoUrl(String photoUrl) {
        this.profile.setPhotoUrl(photoUrl);
    }

    public String getAliasName() {
        return this.alias.getAliasName();
    }

    public void setAliasName(String aliasName) {
        this.alias.setAliasName(aliasName);
    }
}