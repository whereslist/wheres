package com.wheres.api.favorite.domain.repository;

import com.wheres.api.favorite.domain.entity.Favorite;
import com.wheres.api.follow.domain.entity.TargetType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface FavoriteRepository {
    Optional<Favorite> findByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId);

    Favorite save(Favorite favorite);

    void deleteByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId);

    Page<Favorite> findByFollowerId(UUID followerId, Pageable pageable);

    Page<Favorite> findFavorites(TargetType type, UUID targetId, Pageable pageable);

    long countFavorites(TargetType type, UUID targetId);

    long countFavoriting(UUID followerId);

    List<Favorite> findAllByFollower(UUID followerId);

    /** Feed: favorites made BY persons whose alias names are in the given set. */
    List<Favorite> findByFollowerPersonAliasNames(Set<String> aliasNames, int limit);

    /** Count favorites gained since a given instant (for trending). */
    long countFavoritesSince(com.wheres.api.follow.domain.entity.TargetType type, UUID targetId, java.time.Instant since);

    /** Batch: count favorites per target ID for a given type. */
    Map<UUID, Long> countFavoritesByTargetIds(TargetType type, Collection<UUID> targetIds);

    /** Batch: count favorites gained since a date per target ID. */
    Map<UUID, Long> countFavoritesSinceByTargetIds(TargetType type, Collection<UUID> targetIds, java.time.Instant since);
}
