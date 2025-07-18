package com.wheres.api.search.domain.repository;

import com.wheres.api.place.domain.entity.Place;

public interface PlaceSearchRepository {
    void save(Place place);
}
