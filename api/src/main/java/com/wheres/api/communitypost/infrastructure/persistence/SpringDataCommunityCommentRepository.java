package com.wheres.api.communitypost.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataCommunityCommentRepository extends JpaRepository<CommunityCommentEntity, UUID> {

    @EntityGraph(attributePaths = {"ownerAlias"})
    Page<CommunityCommentEntity> findByPostIdOrderByCreatedAtAsc(UUID postId, Pageable pageable);

    @EntityGraph(attributePaths = {"ownerAlias"})
    Optional<CommunityCommentEntity> findById(UUID id);

    long countByPostId(UUID postId);
}
