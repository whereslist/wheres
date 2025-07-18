package com.wheres.api.place.application.usecase;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.wheres.api.place.application.dto.PlaceResponseDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;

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
    public PlaceResponseDTO executeAsDto(String aliasName) {
        return this.execute(aliasName)
                .map(PlaceMapper::toDTO)
                .orElseThrow(() -> new PlaceNotFoundException("Place not found with alias name: " + aliasName));
    }
}
