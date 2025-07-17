package com.whereslist.api.place.application.usecase;

import com.whereslist.api.place.domain.repository.PlaceRepository;
import com.whereslist.api.search.application.usecase.CreatePlaceDocumentUseCase;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class UpdatePlaceNameUseCase {
    private final PlaceRepository placeRepository;
    private final CreatePlaceDocumentUseCase createPlaceDocumentUseCase;

    public UpdatePlaceNameUseCase(PlaceRepository placeRepository,
                                  CreatePlaceDocumentUseCase createPlaceDocumentUseCase) {
        this.placeRepository = placeRepository;
        this.createPlaceDocumentUseCase = createPlaceDocumentUseCase;
    }

    @Transactional
    public void execute(String aliasName, String name) {
        var place = placeRepository.getPlaceByAliasName(aliasName);
        place.setName(name);
        placeRepository.save(place);
        createPlaceDocumentUseCase.execute(place);
    }
}
