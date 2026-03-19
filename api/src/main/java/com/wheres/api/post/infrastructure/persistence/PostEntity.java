package com.wheres.api.post.infrastructure.persistence;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.place.infrastructure.persistence.PlaceEntity;
import com.wheres.api.post.domain.model.AudienceType;
import com.wheres.api.post.domain.model.PostStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "posts", indexes = {
        @Index(name = "idx_posts_slug", columnList = "slug"),
        @Index(name = "idx_posts_owner_account", columnList = "owner_account_id"),
        @Index(name = "idx_posts_owner_alias", columnList = "owner_alias_id"),
        @Index(name = "idx_posts_audience_status", columnList = "audience_type, status, created_at"),
        @Index(name = "idx_posts_created_at", columnList = "created_at")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class PostEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 300)
    private String slug;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_alias_id", nullable = false)
    private AliasEntity ownerAlias;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "audience_type", nullable = false, length = 20)
    private AudienceType audienceType = AudienceType.NEIGHBORHOOD;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PostStatus status = PostStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private PlaceEntity placeEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id")
    private AddressEntity addressEntity;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private Set<PostPhotoEntity> photos = new LinkedHashSet<>();

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<PostMentionEntity> mentions = new LinkedHashSet<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "view_count", nullable = false)
    private long viewCount = 0;

    @Column(name = "comment_count", nullable = false)
    private long commentCount = 0;

    @Column(name = "reaction_count", nullable = false)
    private long reactionCount = 0;
}
