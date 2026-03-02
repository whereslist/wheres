package com.wheres.api.follow.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataFollowRepository extends JpaRepository<FollowEntity, UUID> {
    Optional<FollowEntity> findByFollowerIdAndTargetTypeAndTargetId(UUID followerId, String targetType, UUID targetId);

    void deleteByFollowerIdAndTargetTypeAndTargetId(UUID followerId, String targetType, UUID targetId);

    Page<FollowEntity> findByFollowerId(UUID followerId, Pageable p);

    Page<FollowEntity> findByTargetTypeAndTargetId(String targetType, UUID targetId, Pageable p);

    // Count methods for statistics
    long countByTargetTypeAndTargetId(String targetType, UUID targetId);

    long countByFollowerId(UUID followerId);

    List<FollowEntity> findAllByFollowerId(UUID followerId);
}