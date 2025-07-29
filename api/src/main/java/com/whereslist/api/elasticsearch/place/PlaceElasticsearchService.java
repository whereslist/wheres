package com.whereslist.api.elasticsearch.place;

import com.whereslist.api.place.entity.Place;

public interface PlaceElasticsearchService {
    void savePlace(Place place);
}
