package com.whereslist.api.place.boundary;

import com.whereslist.api.category.boundary.CategoryResponseDTO;
import com.whereslist.api.openingHour.boundary.OpeningHoursByDayResponseDTO;

public record PlaceResponseDTO(String name,
                               String photoUrl,
                               String aliasName,
                               String description,
                               CategoryResponseDTO category,
                               boolean isOpen,
                               boolean isCommercial,
                               boolean isMobile,
                               boolean isNature,
                               boolean isResidence,
                               boolean isPublicSpace,
                               OpeningHoursByDayResponseDTO openingHoursByDay) {
}
