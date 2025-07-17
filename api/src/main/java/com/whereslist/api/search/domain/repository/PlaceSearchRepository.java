package com.whereslist.api.search.domain.repository;

import com.whereslist.api.place.domain.entity.Place;

public interface PlaceSearchRepository {
    void save(Place place);
}
