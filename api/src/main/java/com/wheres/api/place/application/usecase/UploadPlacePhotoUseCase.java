package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UploadPlacePhotoUseCase {

    private final PlaceRepository placeRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final StorageService storageService;

    public UploadPlacePhotoUseCase(PlaceRepository placeRepository,
                                   GetCurrentAccountUseCase getCurrentAccountUseCase,
                                   StorageService storageService) {
        this.placeRepository = placeRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.storageService = storageService;
    }

    public String execute(String placeAlias, @Validated MultipartFile file) {
        var account = getCurrentAccountUseCase.execute();
        var place = placeRepository.findByAliasName(placeAlias)
                .orElseThrow(() -> new RecordNotFoundException(placeAlias));

        if (!place.getPlaceOwnerAccountId().equals(account.getId())) {
            throw new AccessForbiddenException();
        }

        if (storageService.isInvalidFile(file)) {
            if (place.getPhotoUrl() != null && !place.getPhotoUrl().isBlank()) {
                storageService.deleteFile(place.getPhotoUrl());
            }
            place.setPhotoUrl(null);
            placeRepository.save(place);
            return null;
        }

        var fileName = storageService.uploadFile(file);
        place.setPhotoUrl(fileName);
        placeRepository.save(place);
        return storageService.load(fileName);
    }

}
