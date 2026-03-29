package com.wheres.api.communitypost.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataCommunityReactionRepository extends JpaRepository<CommunityReactionEntity, UUID> {

    Optional<CommunityReactionEntity> findByPostIdAndOwnerAccountId(UUID postId, UUID ownerAccountId);

    long countByPostId(UUID postId);
}
