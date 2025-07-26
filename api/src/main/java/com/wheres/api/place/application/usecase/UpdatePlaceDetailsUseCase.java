package com.wheres.api.place.application.usecase;

import com.wheres.api.place.application.dto.UpdatePlaceDetailsRequestDTO;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.search.application.usecase.CreatePlaceDocumentUseCase;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UpdatePlaceDetailsUseCase {

    private final PlaceRepository placeRepository;
    private final CreatePlaceDocumentUseCase createPlaceDocumentUseCase;

    public UpdatePlaceDetailsUseCase(PlaceRepository placeRepository,
                                     CreatePlaceDocumentUseCase createPlaceDocumentUseCase) {
        this.placeRepository = placeRepository;
        this.createPlaceDocumentUseCase = createPlaceDocumentUseCase;
    }

    @Transactional
    public void execute(UpdatePlaceDetailsRequestDTO dto) {
        var place = placeRepository.getPlaceByAliasName(aliasName);
        place.setName(name);
        placeRepository.save(place);
        createPlaceDocumentUseCase.execute(place);
    }
}
