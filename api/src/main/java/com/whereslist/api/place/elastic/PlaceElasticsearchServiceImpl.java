package com.whereslist.api.place.elastic;

import com.whereslist.api.place.Place;
import com.whereslist.api.place.PlaceRequestMapper;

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
