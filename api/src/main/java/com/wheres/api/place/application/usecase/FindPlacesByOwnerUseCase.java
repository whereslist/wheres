package com.wheres.api.place.application.usecase;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class FindPlacesByOwnerUseCase {
    private final PlaceRepository placeRepository;

    public FindPlacesByOwnerUseCase(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    public List<Place> execute() {
        return placeRepository.listByOwner(1L);
    }

}
