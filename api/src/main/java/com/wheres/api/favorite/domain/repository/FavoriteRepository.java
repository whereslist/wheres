package com.wheres.api.favorite.domain.repository;

import com.wheres.api.favorite.domain.entity.Favorite;
import com.wheres.api.follow.domain.entity.TargetType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FavoriteRepository {
    Optional<Favorite> findByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId);

    Favorite save(Favorite favorite);

    void deleteByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId);

    Page<Favorite> findByFollowerId(UUID followerId, Pageable pageable);

    Page<Favorite> findFavorites(TargetType type, UUID targetId, Pageable pageable);

    // Count / existence helpers
    long countFavorites(TargetType type, UUID targetId);

    long countFavoriting(UUID followerId);

    List<Favorite> findAllByFollower(UUID followerId);
}
