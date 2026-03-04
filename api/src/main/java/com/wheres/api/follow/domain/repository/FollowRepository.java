package com.wheres.api.follow.domain.repository;

import com.wheres.api.follow.domain.entity.Follow;
import com.wheres.api.follow.domain.entity.TargetType;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface FollowRepository {
    Optional<Follow> findByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId);

    Follow save(Follow follow);

    void deleteByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId);

    List<Follow> findByFollower(UUID followerId, int page, int size);

    List<Follow> findFollowers(TargetType type, UUID targetId, int page, int size);

    long countFollowers(TargetType type, UUID targetId);

    long countFollowing(UUID followerId);

    List<Follow> findAllByFollower(UUID followerId);

    /** Feed: follows made BY persons whose alias names are in the given set. */
    List<Follow> findByFollowerPersonAliasNames(Set<String> aliasNames, int limit);

    /** Count followers gained since a given instant (for trending). */
    long countFollowersSince(TargetType type, UUID targetId, java.time.Instant since);
}
