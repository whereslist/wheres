package com.whereslist.api.place.control;

import com.whereslist.api.category.entity.Category;
import com.whereslist.api.openingHour.boundary.OpeningHoursByDayResponseDTO;
import com.whereslist.api.place.boundary.PlaceResponseDTO;
import com.whereslist.api.place.entity.Place;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PlaceResponseMapper {

    @Value("${file.upload.base-url}")
    private String baseUrl;

    public PlaceResponseDTO toDTO(Place place, Category category, boolean isOpen, OpeningHoursByDayResponseDTO openingHoursByDay){
        if (place == null) {
            return null;
        }

        String photoUrl = null;
        if (place.getPhotoUrl() != null) {
            photoUrl = baseUrl + place.getPhotoUrl();
        }

        return new PlaceResponseDTO(
                place.getName(),
                photoUrl,
                place.getAlias().getAliasName(),
                place.getDescription(),
                category != null ? category.getName() : null,
                isOpen,
                openingHoursByDay);
    }

}
