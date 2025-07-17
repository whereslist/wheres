package com.whereslist.api.place.application.usecase;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.place.application.dto.PlaceResponseDTO;
import com.whereslist.api.place.domain.entity.Place;
import com.whereslist.api.place.domain.repository.PlaceRepository;
import com.whereslist.api.shared.exception.RecordNotFoundException;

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
