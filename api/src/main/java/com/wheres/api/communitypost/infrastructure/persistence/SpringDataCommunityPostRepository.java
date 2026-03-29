package com.wheres.api.communitypost.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataCommunityPostRepository extends JpaRepository<CommunityPostEntity, UUID> {

    @EntityGraph(attributePaths = {"authorAlias"})
    Optional<CommunityPostEntity> findBySlug(String slug);

    @EntityGraph(attributePaths = {"authorAlias"})
    Page<CommunityPostEntity> findByCommunityIdOrderByCreatedAtDesc(UUID communityId, Pageable pageable);

    @EntityGraph(attributePaths = {"authorAlias"})
    Page<CommunityPostEntity> findByCommunityIdAndPinnedTrueOrderByCreatedAtDesc(UUID communityId, Pageable pageable);
}
