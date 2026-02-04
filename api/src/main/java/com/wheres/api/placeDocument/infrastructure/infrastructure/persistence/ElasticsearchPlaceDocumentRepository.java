package com.wheres.api.placeDocument.infrastructure.infrastructure.persistence;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.placeDocument.domain.repository.PlaceDocumentRepository;
import com.wheres.api.placeDocument.infrastructure.infrastructure.mapper.PlaceDocumentMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ElasticsearchPlaceDocumentRepository implements PlaceDocumentRepository {

    private final SpringDataElasticsearchPlaceDocumentRepository springDataElasticsearchPlaceDocumentRepository;
    private final PlaceDocumentMapper placeDocumentMapper;

    public ElasticsearchPlaceDocumentRepository(SpringDataElasticsearchPlaceDocumentRepository springDataElasticsearchPlaceDocumentRepository,
                                                PlaceDocumentMapper placeDocumentMapper) {
        this.springDataElasticsearchPlaceDocumentRepository = springDataElasticsearchPlaceDocumentRepository;
        this.placeDocumentMapper = placeDocumentMapper;
    }

    @Override
    public void save(Place place, Long followerCount) {
        springDataElasticsearchPlaceDocumentRepository.save(placeDocumentMapper.toDocument(place, followerCount));
    }

}
