package com.wheres.api.place.domain.repository;

import com.wheres.api.place.domain.entity.Place;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlaceRepository {
    Place save(Place place);

    Optional<Place> findById(UUID id);

    Optional<Place> findByAliasName(String aliasName);

    Optional<UUID> findIdByAliasName(String aliasName);

    List<Place> listByOwner(UUID accountId);

    List<Place> findAll();

    void delete(Place place);
}