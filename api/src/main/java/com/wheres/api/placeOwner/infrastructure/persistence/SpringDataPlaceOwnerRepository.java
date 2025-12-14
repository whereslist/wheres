package com.wheres.api.placeOwner.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataPlaceOwnerRepository extends JpaRepository<PlaceOwnerEntity, Long> {
    @Query(
            "SELECT po FROM PlaceOwnerEntity po "
            + "JOIN FETCH po.accountEntity a "
            + "WHERE a.id = :accountId"
    )
    Optional<PlaceOwnerEntity> findByAccountId(UUID accountId);
}
