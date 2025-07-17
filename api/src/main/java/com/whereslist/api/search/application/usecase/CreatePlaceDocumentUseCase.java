package com.whereslist.api.search.application.usecase;

import com.whereslist.api.place.domain.entity.Place;
import com.whereslist.api.search.infrastructure.persistence.ElasticsearchPlaceSearchRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class CreatePlaceDocumentUseCase {
    private final ElasticsearchPlaceSearchRepository elasticsearchPlaceSearchRepository;

    public CreatePlaceDocumentUseCase(ElasticsearchPlaceSearchRepository elasticsearchPlaceSearchRepository) {
        this.elasticsearchPlaceSearchRepository = elasticsearchPlaceSearchRepository;
    }

    public void execute(Place place) {
        elasticsearchPlaceSearchRepository.save(place);
    }

}
