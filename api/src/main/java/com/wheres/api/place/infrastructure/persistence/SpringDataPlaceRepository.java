package com.wheres.api.place.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataPlaceRepository extends JpaRepository<PlaceEntity, Long> {

    @Query(
            "SELECT p "
                    + "FROM PlaceEntity p "
                    + "JOIN FETCH p.aliasEntity a "
                    + "WHERE a.aliasName = :aliasName"
    )
    Optional<PlaceEntity> findByAliasName(@Param("aliasName") String aliasName);

    @Query(
            "SELECT p "
                    + "FROM PlaceEntity p "
                    + "JOIN FETCH p.placeOwnerEntity po "
                    + "JOIN FETCH po.account a "
                    + "WHERE p.id = :placeId and a.id = :accountId"
    )
    Optional<PlaceEntity> findByIdAndPlaceOwner_Account_Id(@Param("placeId") Long placeId, @Param("accountId") Long accountId);

    @Query(
            "SELECT p FROM PlaceEntity p "
                    + "JOIN FETCH p.placeOwnerEntity po "
                    + "JOIN FETCH po.account a "
                    + "WHERE a.id = :accountId"
    )
    List<PlaceEntity> findAllByPlaceOwner_Account_Id(@Param("accountId") Long accountId);
}
