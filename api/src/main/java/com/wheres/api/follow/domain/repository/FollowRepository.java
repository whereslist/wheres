package com.wheres.api.follow.domain.repository;

import com.wheres.api.follow.domain.entity.Follow;
import com.wheres.api.follow.domain.entity.TargetType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FollowRepository {
    Optional<Follow> findByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId);

    Follow save(Follow follow);

    void deleteByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId);

    List<Follow> findByFollower(UUID followerId, int page, int size);

    List<Follow> findFollowers(TargetType type, UUID targetId, int page, int size);

    // Count methods for statistics
    long countFollowers(TargetType type, UUID targetId);

    long countFollowing(UUID followerId);

    List<Follow> findAllByFollower(UUID followerId);
}
