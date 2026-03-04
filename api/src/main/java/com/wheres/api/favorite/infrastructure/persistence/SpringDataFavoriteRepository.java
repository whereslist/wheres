package com.wheres.api.favorite.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SpringDataFavoriteRepository extends JpaRepository<FavoriteEntity, UUID> {
    Optional<FavoriteEntity> findByFollowerIdAndTargetTypeAndTargetId(UUID followerId, String targetType, UUID targetId);

    void deleteByFollowerIdAndTargetTypeAndTargetId(UUID followerId, String targetType, UUID targetId);

    @Query("select f from FavoriteEntity f where f.followerId = :followerId")
    Page<FavoriteEntity> findByFollowerId(@Param("followerId") UUID followerId, Pageable pageable);

    @Query("select f from FavoriteEntity f where f.targetType = :targetType and f.targetId = :targetId")
    Page<FavoriteEntity> findByTargetTypeAndTargetId(@Param("targetType") String targetType, @Param("targetId") UUID targetId, Pageable pageable);

    long countByTargetTypeAndTargetId(String targetType, UUID targetId);

    long countByFollowerId(UUID followerId);

    List<FavoriteEntity> findAllByFollowerId(UUID followerId);

    /** Feed: favorites made BY persons whose alias names are in the given set. */
    @Query("""
            SELECT f FROM FavoriteEntity f
            WHERE f.followerId IN (
                SELECT p.accountEntity.id FROM PersonEntity p
                JOIN p.aliasEntity a
                WHERE a.aliasName IN :aliasNames
            )
            ORDER BY f.createdAt DESC
            """)
    List<FavoriteEntity> findByFollowerPersonAliasNames(@Param("aliasNames") Set<String> aliasNames, Pageable pageable);

    long countByTargetTypeAndTargetIdAndCreatedAtGreaterThanEqual(String targetType, UUID targetId, java.time.Instant since);
}
