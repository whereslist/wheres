package com.wheres.api.place.domain.repository;

import com.wheres.api.place.domain.entity.Place;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface PlaceRepository {
    Place save(Place place);

    Optional<Place> findById(UUID id);

    Optional<Place> findByAliasName(String aliasName);

    Optional<UUID> findIdByAliasName(String aliasName);

    List<Place> listByOwner(UUID accountId);

    List<Place> findAll();

    Optional<String> findAliasNameById(UUID id);

    Optional<String> findPhotoUrlByAliasName(String aliasName);

    /** Batch-resolve photo URLs for multiple alias names in a single query. */
    Map<String, String> findPhotoUrlsByAliasNameIn(Collection<String> aliasNames);

    /** Lightweight projection: name + photo URL for multiple alias names (for feed). */
    Map<String, String[]> findNameAndPhotoByAliasNameIn(Collection<String> aliasNames);

    void delete(Place place);
}