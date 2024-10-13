package com.whereslist.api.elasticsearch.place;

import com.whereslist.api.place.entity.Place;
import com.whereslist.api.place.control.PlaceRequestMapper;

public class PlaceElasticsearchServiceImpl implements PlaceElasticsearchService {

    private final PlaceElasticsearchRepository placeElasticsearchRepository;
    private final PlaceRequestMapper placeRequestMapper;

    public PlaceElasticsearchServiceImpl(PlaceElasticsearchRepository placeElasticsearchRepository,
                                         PlaceRequestMapper placeRequestMapper) {
        this.placeElasticsearchRepository = placeElasticsearchRepository;
        this.placeRequestMapper = placeRequestMapper;
    }

    @Override
    public void savePlace(Place place) {
        placeElasticsearchRepository.save(placeRequestMapper.toPlaceDocument(place));
    }

}
