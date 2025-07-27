package com.wheres.api.search.application.usecase;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.search.domain.repository.PlaceSearchRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexPlaceUseCase {

    private final PlaceSearchRepository placeSearchRepository;

    public IndexPlaceUseCase(PlaceSearchRepository placeSearchRepository) {
        this.placeSearchRepository = placeSearchRepository;
    }

    public void execute(Place place) {
        placeSearchRepository.save(place);
    }

}
