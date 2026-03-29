package com.wheres.api.community.infrastructure.persistence;

import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.community.domain.model.CommunityVisibility;
import com.wheres.api.shared.feature.infrastructure.persistence.ProfileEmbeddable;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "communities", indexes = {
        @Index(name = "idx_communities_owner", columnList = "owner_account_id"),
        @Index(name = "idx_communities_alias", columnList = "alias_id", unique = true)
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class CommunityEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "owner_account_id", nullable = false)
    @NotNull
    private UUID ownerAccountId;

    @Embedded
    @Valid
    private ProfileEmbeddable profile = new ProfileEmbeddable();

    @JoinColumn(name = "alias_id", nullable = false)
    @NotNull
    @OneToOne(cascade = CascadeType.ALL, optional = false, fetch = FetchType.LAZY)
    private AliasEntity aliasEntity;

    @Column(name = "about", columnDefinition = "TEXT")
    private String about;

    @Column(name = "guidelines", columnDefinition = "TEXT")
    private String guidelines;

    @Column(name = "location_hint", length = 120)
    private String locationHint;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 20)
    private CommunityVisibility visibility = CommunityVisibility.PUBLIC;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "community_tags", joinColumns = @JoinColumn(name = "community_id"))
    @Column(name = "tag", length = 40)
    private List<String> tags = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
