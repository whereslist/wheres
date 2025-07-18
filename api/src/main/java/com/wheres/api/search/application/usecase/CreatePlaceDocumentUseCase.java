package com.wheres.api.search.application.usecase;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.search.infrastructure.persistence.ElasticsearchPlaceSearchRepository;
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
