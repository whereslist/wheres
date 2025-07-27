package com.wheres.api.search.infrastructure.persistence;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.search.domain.repository.PlaceSearchRepository;
import com.wheres.api.search.infrastructure.mapper.PlaceDocumentMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ElasticsearchPlaceRepository implements PlaceSearchRepository {

    private final SpringDataElasticsearchPlaceRepository springDataElasticsearchPlaceRepository;
    private final PlaceDocumentMapper placeDocumentMapper;

    public ElasticsearchPlaceRepository(SpringDataElasticsearchPlaceRepository springDataElasticsearchPlaceRepository,
                                        PlaceDocumentMapper placeDocumentMapper) {
        this.springDataElasticsearchPlaceRepository = springDataElasticsearchPlaceRepository;
        this.placeDocumentMapper = placeDocumentMapper;
    }

    @Override
    public void save(Place place) {
        springDataElasticsearchPlaceRepository.save(placeDocumentMapper.toDocument(place));
    }

}
