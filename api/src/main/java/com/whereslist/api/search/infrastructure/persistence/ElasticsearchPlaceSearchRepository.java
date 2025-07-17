package com.whereslist.api.search.infrastructure.persistence;

import com.whereslist.api.place.domain.entity.Place;
import com.whereslist.api.search.domain.repository.PlaceSearchRepository;
import com.whereslist.api.search.infrastructure.mapper.PlaceDocumentMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ElasticsearchPlaceSearchRepository implements PlaceSearchRepository {
    private final SpringDataPlaceSearchRepository springDataPlaceSearchRepository;
    private final PlaceDocumentMapper placeDocumentMapper;

    public ElasticsearchPlaceSearchRepository(SpringDataPlaceSearchRepository springDataPlaceSearchRepository,
                                              PlaceDocumentMapper placeDocumentMapper) {
        this.springDataPlaceSearchRepository = springDataPlaceSearchRepository;
        this.placeDocumentMapper = placeDocumentMapper;
    }

    @Override
    public void save(Place place) {
        springDataPlaceSearchRepository.save(placeDocumentMapper.toDocument(place));
    }

}
