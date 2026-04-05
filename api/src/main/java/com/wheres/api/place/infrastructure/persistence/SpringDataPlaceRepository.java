package com.wheres.api.place.infrastructure.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPlaceRepository extends JpaRepository<PlaceEntity, UUID> {

    @Query(
            "SELECT p FROM PlaceEntity p "
                    + "JOIN FETCH p.aliasEntity a "
                    + "LEFT JOIN FETCH p.addressEntity addr "
                    + "LEFT JOIN FETCH addr.countryEntity c "
                    + "LEFT JOIN FETCH addr.regionEntity r "
                    + "LEFT JOIN FETCH addr.streetEntity s "
                    + "LEFT JOIN FETCH s.cityEntity sc "
                    + "LEFT JOIN FETCH sc.regionEntity scr "
                    + "LEFT JOIN FETCH sc.timeZoneEntity sct "
                    + "WHERE a.aliasName = :aliasName"
    )
    Optional<PlaceEntity> findByAliasName(@Param("aliasName") String aliasName);

    @Query(
            "SELECT p.id FROM PlaceEntity p "
                    + "JOIN p.aliasEntity a "
                    + "WHERE a.aliasName = :aliasName"
    )
    Optional<UUID> findIdByAliasEntity_AliasName(@Param("aliasName") String aliasName);

    @Query(
            "SELECT p FROM PlaceEntity p "
                    + "JOIN FETCH p.placeOwnerEntity po "
                    + "JOIN FETCH po.accountEntity a "
                    + "WHERE a.id = :accountId"
    )
    List<PlaceEntity> findAllByAccountId(@Param("accountId") UUID accountId);

    @Query("SELECT p.aliasEntity.aliasName FROM PlaceEntity p WHERE p.id = :id")
    Optional<String> findAliasNameById(@Param("id") UUID id);

    @Query("SELECT p.profile.photoUrl FROM PlaceEntity p JOIN p.aliasEntity a WHERE a.aliasName = :aliasName")
    Optional<String> findPhotoUrlByAliasName(@Param("aliasName") String aliasName);

    @Query("SELECT a.aliasName, p.profile.photoUrl FROM PlaceEntity p JOIN p.aliasEntity a WHERE a.aliasName IN :aliasNames")
    List<Object[]> findPhotoUrlsByAliasNameIn(@Param("aliasNames") Collection<String> aliasNames);

    /** Lightweight projection: name + photo URL for multiple alias names (for feed). */
    @Query("SELECT a.aliasName, p.profile.name, p.profile.photoUrl FROM PlaceEntity p JOIN p.aliasEntity a WHERE a.aliasName IN :aliasNames")
    List<Object[]> findNameAndPhotoByAliasNameIn(@Param("aliasNames") Collection<String> aliasNames);

    /**
     * Finds places within a geographic radius using the Haversine formula.
     */
    @Query(nativeQuery = true, value = """
            SELECT p.* FROM places p
            JOIN addresses a ON a.id = p.address_id
            WHERE a.latitude IS NOT NULL
              AND a.longitude IS NOT NULL
              AND (
                6371 * ACOS(
                  LEAST(1.0, GREATEST(-1.0,
                    COS(RADIANS(:lat)) * COS(RADIANS(a.latitude))
                    * COS(RADIANS(a.longitude) - RADIANS(:lon))
                    + SIN(RADIANS(:lat)) * SIN(RADIANS(a.latitude))
                  ))
                )
              ) <= :radiusKm
            """)
    List<PlaceEntity> findNearby(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusKm") double radiusKm,
            Pageable pageable);

    @Query("SELECT p FROM PlaceEntity p WHERE p.websiteUrl IS NOT NULL AND p.id NOT IN :excludeIds")
    List<PlaceEntity> findWithWebsiteUrlExcluding(
            @Param("excludeIds") Collection<UUID> excludeIds,
            Pageable pageable);

    @Query("SELECT p FROM PlaceEntity p WHERE p.websiteUrl IS NOT NULL")
    List<PlaceEntity> findAllWithWebsiteUrl(Pageable pageable);

    /**
     * Finds places within a bounding box (for map viewport).
     */
    @Query(nativeQuery = true, value = """
            SELECT p.* FROM places p
            JOIN addresses a ON a.id = p.address_id
            WHERE a.latitude IS NOT NULL
              AND a.longitude IS NOT NULL
              AND a.latitude BETWEEN :swLat AND :neLat
              AND a.longitude BETWEEN :swLon AND :neLon
            """)
    List<PlaceEntity> findWithinBounds(
            @Param("swLat") double swLat,
            @Param("swLon") double swLon,
            @Param("neLat") double neLat,
            @Param("neLon") double neLon,
            Pageable pageable);
}
