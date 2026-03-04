package com.wheres.api.favorite.infrastructure.persistence;

import com.wheres.api.favorite.domain.entity.Favorite;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.favorite.infrastructure.mapper.FavoriteMapper;
import com.wheres.api.follow.domain.entity.TargetType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.time.Instant;

@Repository
public class JpaFavoriteRepository implements FavoriteRepository {
    private final SpringDataFavoriteRepository springDataFavoriteRepository;
    private final FavoriteMapper favoriteMapper;

    public JpaFavoriteRepository(SpringDataFavoriteRepository springDataFavoriteRepository,
                                 FavoriteMapper favoriteMapper) {
        this.springDataFavoriteRepository = springDataFavoriteRepository;
        this.favoriteMapper = favoriteMapper;
    }

    @Override
    public java.util.Optional<Favorite> findByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId) {
        return springDataFavoriteRepository.findByFollowerIdAndTargetTypeAndTargetId(followerId, type.name(), targetId)
                .map(favoriteMapper::toDomain);
    }

    @Override
    public Favorite save(Favorite favorite) {
        FavoriteEntity e = favoriteMapper.toEntity(favorite);
        FavoriteEntity saved = springDataFavoriteRepository.save(e);
        return favoriteMapper.toDomain(saved);
    }

    @Override
    public void deleteByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId) {
        springDataFavoriteRepository.deleteByFollowerIdAndTargetTypeAndTargetId(followerId, type.name(), targetId);
    }

    @Override
    public Page<Favorite> findByFollowerId(UUID followerId, Pageable pageable) {
        var page = springDataFavoriteRepository.findByFollowerId(followerId, pageable);
        return page.map(favoriteMapper::toDomain);
    }

    @Override
    public Page<Favorite> findFavorites(TargetType type, UUID targetId, Pageable pageable) {
        var page = springDataFavoriteRepository.findByTargetTypeAndTargetId(type.name(), targetId, pageable);
        return page.map(favoriteMapper::toDomain);
    }

    @Override
    public long countFavorites(TargetType type, UUID targetId) {
        return springDataFavoriteRepository.countByTargetTypeAndTargetId(type.name(), targetId);
    }

    @Override
    public long countFavoriting(UUID followerId) {
        return springDataFavoriteRepository.countByFollowerId(followerId);
    }

    @Override
    public List<Favorite> findAllByFollower(UUID followerId) {
        return springDataFavoriteRepository.findAllByFollowerId(followerId)
                .stream()
                .map(favoriteMapper::toDomain)
                .toList();
    }

    @Override
    public List<Favorite> findByFollowerPersonAliasNames(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springDataFavoriteRepository
                .findByFollowerPersonAliasNames(aliasNames, PageRequest.of(0, limit))
                .stream()
                .map(favoriteMapper::toDomain)
                .toList();
    }

    @Override
    public long countFavoritesSince(TargetType type, UUID targetId, Instant since) {
        return springDataFavoriteRepository.countByTargetTypeAndTargetIdAndCreatedAtGreaterThanEqual(
                type.name(), targetId, since);
    }

    @Override
    public Map<UUID, Long> countFavoritesByTargetIds(TargetType type, Collection<UUID> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) return Map.of();
        Map<UUID, Long> result = new HashMap<>();
        springDataFavoriteRepository.countFavoritesByTargetIds(type.name(), targetIds)
                .forEach(row -> result.put((UUID) row[0], (Long) row[1]));
        return result;
    }

    @Override
    public Map<UUID, Long> countFavoritesSinceByTargetIds(TargetType type, Collection<UUID> targetIds, Instant since) {
        if (targetIds == null || targetIds.isEmpty()) return Map.of();
        Map<UUID, Long> result = new HashMap<>();
        springDataFavoriteRepository.countFavoritesSinceByTargetIds(type.name(), targetIds, since)
                .forEach(row -> result.put((UUID) row[0], (Long) row[1]));
        return result;
    }
}
