package com.whereslist.api.place.boundary;

import com.whereslist.api.openingHour.boundary.OpeningHoursByDayResponseDTO;

public record PlaceResponseDTO(String name,
                               String photoUrl,
                               String aliasName,
                               String description,
                               String category,
                               boolean isOpen,
                               OpeningHoursByDayResponseDTO openingHoursByDay) {

}
