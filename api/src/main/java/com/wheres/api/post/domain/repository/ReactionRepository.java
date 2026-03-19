package com.wheres.api.post.domain.repository;

import com.wheres.api.post.domain.entity.Reaction;
import com.wheres.api.post.domain.model.ReactionType;

import java.util.Optional;
import java.util.UUID;

public interface ReactionRepository {

    Reaction save(Reaction reaction);

    Optional<Reaction> findByPostIdAndOwnerAccountId(UUID postId, UUID ownerAccountId);

    long countByPostId(UUID postId);

    long countByPostIdAndReactionType(UUID postId, ReactionType reactionType);

    void delete(Reaction reaction);
}
