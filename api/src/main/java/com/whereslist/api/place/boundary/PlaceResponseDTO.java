package com.whereslist.api.place.boundary;

public record PlaceResponseDTO(String name, String photoUrl, String aliasName, String description,
                               String category, boolean isOpen) {

}
