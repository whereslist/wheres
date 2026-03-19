package com.wheres.api.post.infrastructure.persistence;

import com.wheres.api.post.domain.model.ReactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataReactionRepository extends JpaRepository<ReactionEntity, UUID> {

    Optional<ReactionEntity> findByPostIdAndOwnerAccountId(UUID postId, UUID ownerAccountId);

    long countByPostId(UUID postId);

    long countByPostIdAndReactionType(UUID postId, ReactionType reactionType);
}
