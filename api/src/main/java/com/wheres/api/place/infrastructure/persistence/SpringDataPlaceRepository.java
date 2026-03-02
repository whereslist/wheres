package com.wheres.api.place.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}
