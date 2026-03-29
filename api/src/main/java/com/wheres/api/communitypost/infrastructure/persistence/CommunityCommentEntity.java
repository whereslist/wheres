package com.wheres.api.communitypost.infrastructure.persistence;

import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "community_post_comments", indexes = {
        @Index(name = "idx_community_post_comments_post", columnList = "post_id"),
        @Index(name = "idx_community_post_comments_owner", columnList = "owner_account_id"),
        @Index(name = "idx_community_post_comments_created", columnList = "post_id, created_at")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class CommunityCommentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "post_id", nullable = false)
    private UUID postId;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_alias_id", nullable = false)
    private AliasEntity ownerAlias;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
