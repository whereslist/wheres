package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UploadPlacePhotoUseCase {

    private final PlaceRepository placeRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final StorageGateway storageGateway;

    public UploadPlacePhotoUseCase(PlaceRepository placeRepository,
                                   GetCurrentAccountUseCase getCurrentAccountUseCase,
                                   StorageGateway storageGateway) {
        this.placeRepository = placeRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.storageGateway = storageGateway;
    }

    @Transactional
    public Place execute(String placeAlias, FileInput fileInput) {
        var account = getCurrentAccountUseCase.execute();
        var place = placeRepository.findByAliasName(placeAlias)
                .orElseThrow(() -> new RecordNotFoundException(placeAlias));

        if (!place.getPlaceOwnerAccountId().equals(account.getId())) {
            throw new AccessForbiddenException();
        }

        String oldPhotoPath = place.getPhotoUrl();

        if (oldPhotoPath != null && !oldPhotoPath.isBlank()) {
            storageGateway.deleteFile(oldPhotoPath);
        }

        var context = new UploadContext(account.getId().toString(), "photos");
        String newPhotoPath = storageGateway.uploadFile(fileInput, context);

        place.setPhotoUrl(newPhotoPath);
        placeRepository.save(place);

        return place;
    }

}
