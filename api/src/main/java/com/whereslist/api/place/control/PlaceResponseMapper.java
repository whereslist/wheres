package com.whereslist.api.place.control;

import com.whereslist.api.category.boundary.CategoryResponseDTO;
import com.whereslist.api.openingHour.boundary.OpeningHoursByDayResponseDTO;
import com.whereslist.api.place.boundary.PlaceResponseDTO;
import com.whereslist.api.place.entity.Place;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PlaceResponseMapper {

    @Value("${file.upload.base-url}")
    private String baseUrl;

    public PlaceResponseDTO toDTO(Place place, OpeningHoursByDayResponseDTO openingHoursByDay) {

        if (place == null) {
            return null;
        }

        String photoUrl = null;

        if (place.getPhotoUrl() != null) {
            photoUrl = baseUrl + place.getPhotoUrl();
        }

        CategoryResponseDTO categoryResponseDTO = new CategoryResponseDTO(
                place.getCategory().getId(),
                place.getCategory().getName());

        return new PlaceResponseDTO(
                place.getName(),
                photoUrl,
                place.getAlias().getAliasName(),
                place.getDescription(),
                categoryResponseDTO,
                place.isOpen(),
                place.getFilter().isCommercial(),
                place.getFilter().isMobile(),
                place.getFilter().isNature(),
                place.getFilter().isResidence(),
                place.getFilter().isPublicSpace(),
                openingHoursByDay);
    }

}
