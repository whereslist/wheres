package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeletePlacePhotoUseCase {

    private final PlaceRepository placeRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final StorageGateway storageGateway;

    public DeletePlacePhotoUseCase(PlaceRepository placeRepository,
                                   GetCurrentAccountUseCase getCurrentAccountUseCase,
                                   StorageGateway storageGateway) {
        this.placeRepository = placeRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.storageGateway = storageGateway;
    }

    @Transactional
    public void execute(String placeAlias) {
        var account = getCurrentAccountUseCase.execute();
        var place = placeRepository.findByAliasName(placeAlias)
                .orElseThrow(() -> new IllegalArgumentException(placeAlias));

        if (!place.getPlaceOwnerAccountId().equals(account.getId())) {
            throw new IllegalArgumentException();
        }

        String photoPath = place.getPhotoUrl();
        if (photoPath != null && !photoPath.isBlank()) {
            storageGateway.deleteFile(photoPath);
            place.setPhotoUrl(null);
            placeRepository.save(place);
        }
    }

}
