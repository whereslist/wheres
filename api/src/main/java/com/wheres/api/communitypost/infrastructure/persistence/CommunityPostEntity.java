package com.wheres.api.communitypost.infrastructure.persistence;

import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "community_posts", indexes = {
        @Index(name = "idx_community_posts_slug", columnList = "slug", unique = true),
        @Index(name = "idx_community_posts_community_created", columnList = "community_id, created_at"),
        @Index(name = "idx_community_posts_author_account", columnList = "author_account_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class CommunityPostEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 300)
    private String slug;

    @Column(name = "community_id", nullable = false)
    @NotNull
    private UUID communityId;

    @Column(name = "author_account_id", nullable = false)
    @NotNull
    private UUID authorAccountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_alias_id", nullable = false)
    @NotNull
    private AliasEntity authorAlias;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "comment_count", nullable = false)
    private long commentCount = 0L;

    @Column(name = "reaction_count", nullable = false)
    private long reactionCount = 0L;

    @Column(name = "pinned", nullable = false)
    private boolean pinned = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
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
