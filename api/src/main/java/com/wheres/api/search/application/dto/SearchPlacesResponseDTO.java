package com.wheres.api.search.application.dto;

import java.util.List;

public record SearchPlacesResponseDTO(
        List<PlaceDocumentResponseDTO> results,
        long totalHits
) {
}