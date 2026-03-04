package com.wheres.api.follow.infrastructure.persistence;

import com.wheres.api.follow.domain.entity.Follow;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.follow.infrastructure.mapper.FollowMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.time.Instant;

@Repository
public class JpaFollowRepository implements FollowRepository {
    private final SpringDataFollowRepository springDataFollowRepository;
    private final FollowMapper followMapper;

    public JpaFollowRepository(SpringDataFollowRepository springDataFollowRepository,
                               FollowMapper followMapper) {
        this.springDataFollowRepository = springDataFollowRepository;
        this.followMapper = followMapper;
    }

    @Override
    public Optional<Follow> findByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId) {
        return springDataFollowRepository.findByFollowerIdAndTargetTypeAndTargetId(followerId, type.name(), targetId)
                .map(followMapper::toDomain);
    }

    @Override
    public Follow save(Follow follow) {
        FollowEntity e = followMapper.toEntity(follow);
        FollowEntity saved = springDataFollowRepository.save(e);
        return followMapper.toDomain(saved);
    }

    @Override
    public void deleteByFollowerAndTarget(UUID followerId, TargetType type, UUID targetId) {
        springDataFollowRepository.deleteByFollowerIdAndTargetTypeAndTargetId(followerId, type.name(), targetId);
    }

    @Override
    public List<Follow> findByFollower(UUID followerId, int page, int size) {
        return springDataFollowRepository.findByFollowerId(followerId, PageRequest.of(page, size))
                .stream()
                .map(followMapper::toDomain)
                .toList();
    }

    @Override
    public List<Follow> findFollowers(TargetType type, UUID targetId, int page, int size) {
        return springDataFollowRepository.findByTargetTypeAndTargetId(type.name(), targetId, PageRequest.of(page, size))
                .stream()
                .map(followMapper::toDomain)
                .toList();
    }

    @Override
    public long countFollowers(TargetType type, UUID targetId) {
        return springDataFollowRepository.countByTargetTypeAndTargetId(type.name(), targetId);
    }

    @Override
    public long countFollowing(UUID followerId) {
        return springDataFollowRepository.countByFollowerId(followerId);
    }

    @Override
    public List<Follow> findAllByFollower(UUID followerId) {
        return springDataFollowRepository.findAllByFollowerId(followerId)
                .stream()
                .map(followMapper::toDomain)
                .toList();
    }

    @Override
    public List<Follow> findByFollowerPersonAliasNames(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springDataFollowRepository
                .findByFollowerPersonAliasNames(aliasNames, PageRequest.of(0, limit))
                .stream()
                .map(followMapper::toDomain)
                .toList();
    }

    @Override
    public long countFollowersSince(TargetType type, UUID targetId, Instant since) {
        return springDataFollowRepository.countByTargetTypeAndTargetIdAndCreatedAtGreaterThanEqual(
                type.name(), targetId, since);
    }

    @Override
    public Map<UUID, Long> countFollowersByTargetIds(TargetType type, Collection<UUID> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) return Map.of();
        Map<UUID, Long> result = new HashMap<>();
        springDataFollowRepository.countFollowersByTargetIds(type.name(), targetIds)
                .forEach(row -> result.put((UUID) row[0], (Long) row[1]));
        return result;
    }

    @Override
    public Map<UUID, Long> countFollowersSinceByTargetIds(TargetType type, Collection<UUID> targetIds, Instant since) {
        if (targetIds == null || targetIds.isEmpty()) return Map.of();
        Map<UUID, Long> result = new HashMap<>();
        springDataFollowRepository.countFollowersSinceByTargetIds(type.name(), targetIds, since)
                .forEach(row -> result.put((UUID) row[0], (Long) row[1]));
        return result;
    }
}
