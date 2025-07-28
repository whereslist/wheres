package com.wheres.api.place.infrastructure.presenter;

import com.wheres.api.category.application.dto.CategoryDTO;
import com.wheres.api.place.application.dto.PlaceFilterDTO;
import com.wheres.api.place.application.dto.PlaceProfileResponseDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Locale;

@Component
public class PlacePresenter {

    private final StorageGateway storageGateway;

    public PlacePresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public PlaceProfileResponseDTO toPlaceProfileResponseDTO(Place place) {
        if (place == null) {
            return null;
        }

        String securePhotoUrl = generateSecurePhotoUrl(place.getPhotoUrl());

        var profileDto = new ProfileDTO(
                place.getName(),
                place.getDescription(),
                securePhotoUrl
        );
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        var categoryDto = new CategoryDTO(
                place.getCategoryId(),
                place.getCategoryName(currentUserLocale)
        );

        var filterDto = new PlaceFilterDTO(
                place.getPlaceFilter().isCommercial(),
                place.getPlaceFilter().isMobile(),
                place.getPlaceFilter().isNature(),
                place.getPlaceFilter().isResidence(),
                place.getPlaceFilter().isPublicSpace()
        );

        return new PlaceProfileResponseDTO(
                profileDto,
                place.getAliasName(),
                categoryDto,
                place.isOpen(),
                filterDto,
                place.getOpeningHours()
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}