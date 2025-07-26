package com.wheres.api.place.domain.repository;

import com.wheres.api.place.domain.entity.Place;

import java.util.List;
import java.util.Optional;

public interface PlaceRepository {
    Place save(Place place);

    Optional<Place> findById(Long id);

    Optional<Place> findByAliasName(String aliasName);

    List<Place> listByOwner(Long accountId);

    void delete(Place place);
}