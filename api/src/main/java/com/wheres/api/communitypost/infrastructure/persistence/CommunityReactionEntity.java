package com.wheres.api.communitypost.infrastructure.persistence;

import com.wheres.api.communitypost.domain.model.CommunityReactionType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "community_post_reactions", indexes = {
        @Index(name = "idx_community_post_reactions_post", columnList = "post_id"),
        @Index(name = "idx_community_post_reactions_unique", columnList = "post_id, owner_account_id", unique = true)
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class CommunityReactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "post_id", nullable = false)
    private UUID postId;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "reaction_type", nullable = false, length = 10)
    private CommunityReactionType reactionType = CommunityReactionType.LIKE;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
