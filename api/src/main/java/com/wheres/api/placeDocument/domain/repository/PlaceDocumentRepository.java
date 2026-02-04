package com.wheres.api.placeDocument.domain.repository;

import com.wheres.api.place.domain.entity.Place;

public interface PlaceDocumentRepository {
    void save(Place place, Long followerCount);
}
