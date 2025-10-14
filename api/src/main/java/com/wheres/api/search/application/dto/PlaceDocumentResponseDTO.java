package com.wheres.api.search.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlaceDocumentResponseDTO(
        String photoUrl,
        String name,
        String address,
        String category
) {
}