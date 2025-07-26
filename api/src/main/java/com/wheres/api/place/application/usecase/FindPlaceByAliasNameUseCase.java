package com.wheres.api.place.application.usecase;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindPlaceByAliasNameUseCase {
    private final PlaceRepository placeRepository;

    public FindPlaceByAliasNameUseCase(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    public Place execute(String aliasName) {
        return placeRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));
    }
}
