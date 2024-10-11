package com.whereslist.api.place.elastic;

import com.whereslist.api.person.Person;
import com.whereslist.api.place.Place;

public interface PlaceElasticsearchService {
    void savePlace(Place place);
}
