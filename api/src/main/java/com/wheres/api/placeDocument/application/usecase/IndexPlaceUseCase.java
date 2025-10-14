package com.wheres.api.placeDocument.application.usecase;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.placeDocument.domain.repository.PlaceDocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexPlaceUseCase {

    private final PlaceDocumentRepository placeDocumentRepository;

    public IndexPlaceUseCase(PlaceDocumentRepository placeDocumentRepository) {
        this.placeDocumentRepository = placeDocumentRepository;
    }

    public void execute(Place place) {
        placeDocumentRepository.save(place);
    }

}
