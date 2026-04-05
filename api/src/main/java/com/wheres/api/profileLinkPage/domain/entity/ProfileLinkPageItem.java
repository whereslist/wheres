package com.wheres.api.profileLinkPage.domain.entity;

import com.wheres.api.profileLinkPage.domain.model.ProfileLinkEntityType;
import com.wheres.api.profileLinkPage.domain.model.ProfileLinkItemType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "label", "position"})
public class ProfileLinkPageItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1886226323834838798L;

    private UUID id;
    private ProfileLinkItemType type;
    private String label;
    private String url;
    private ProfileLinkEntityType entityType;
    private String entityAliasOrSlug;
    private Integer position;
    private boolean active;
}
