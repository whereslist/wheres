package com.wheres.api.communitypost.domain.repository;

import com.wheres.api.communitypost.domain.entity.CommunityReaction;

import java.util.Optional;
import java.util.UUID;

public interface CommunityReactionRepository {

    CommunityReaction save(CommunityReaction reaction);

    Optional<CommunityReaction> findByPostIdAndOwnerAccountId(UUID postId, UUID ownerAccountId);

    long countByPostId(UUID postId);

    void delete(CommunityReaction reaction);
}
