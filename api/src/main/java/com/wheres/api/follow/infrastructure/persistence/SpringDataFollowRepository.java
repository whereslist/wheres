package com.wheres.api.follow.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SpringDataFollowRepository extends JpaRepository<FollowEntity, UUID> {
    Optional<FollowEntity> findByFollowerIdAndTargetTypeAndTargetId(UUID followerId, String targetType, UUID targetId);

    void deleteByFollowerIdAndTargetTypeAndTargetId(UUID followerId, String targetType, UUID targetId);

    Page<FollowEntity> findByFollowerId(UUID followerId, Pageable p);

    Page<FollowEntity> findByTargetTypeAndTargetId(String targetType, UUID targetId, Pageable p);

    long countByTargetTypeAndTargetId(String targetType, UUID targetId);

    long countByFollowerId(UUID followerId);

    List<FollowEntity> findAllByFollowerId(UUID followerId);

    /** Feed: follows made BY persons whose alias names are in the given set. */
    @Query("""
            SELECT f FROM FollowEntity f
            WHERE f.followerId IN (
                SELECT p.accountEntity.id FROM PersonEntity p
                JOIN p.aliasEntity a
                WHERE a.aliasName IN :aliasNames
            )
            ORDER BY f.createdAt DESC
            """)
    List<FollowEntity> findByFollowerPersonAliasNames(@Param("aliasNames") Set<String> aliasNames, Pageable pageable);

    long countByTargetTypeAndTargetIdAndCreatedAtGreaterThanEqual(String targetType, UUID targetId, java.time.Instant since);

    /** Batch: count followers per target ID for a given type. */
    @Query("SELECT f.targetId, COUNT(f) FROM FollowEntity f WHERE f.targetType = :type AND f.targetId IN :targetIds GROUP BY f.targetId")
    List<Object[]> countFollowersByTargetIds(@Param("type") String type, @Param("targetIds") java.util.Collection<UUID> targetIds);

    /** Batch: count followers gained since a date per target ID. */
    @Query("SELECT f.targetId, COUNT(f) FROM FollowEntity f WHERE f.targetType = :type AND f.targetId IN :targetIds AND f.createdAt >= :since GROUP BY f.targetId")
    List<Object[]> countFollowersSinceByTargetIds(@Param("type") String type, @Param("targetIds") java.util.Collection<UUID> targetIds, @Param("since") java.time.Instant since);
}