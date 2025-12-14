package com.wheres.api.placeOwner.domain.repository;

import com.wheres.api.placeOwner.domain.entity.PlaceOwner;

import java.util.Optional;
import java.util.UUID;

public interface PlaceOwnerRepository {
    Optional<PlaceOwner> findById(Long ownerId);

    Optional<PlaceOwner> findByAccountId(UUID accountId);

    PlaceOwner save(PlaceOwner placeOwner);
}