package com.wheres.api.placeOwner.domain.repository;

import com.wheres.api.placeOwner.domain.entity.PlaceOwner;

import java.util.Optional;

public interface PlaceOwnerRepository {
    Optional<PlaceOwner> findById(Long ownerId);

    Optional<PlaceOwner> findByAccountId(Long accountId);

    PlaceOwner save(PlaceOwner placeOwner);
}