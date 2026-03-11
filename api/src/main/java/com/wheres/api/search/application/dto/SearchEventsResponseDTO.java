package com.wheres.api.search.application.dto;

import java.util.List;

public record SearchEventsResponseDTO(
        List<EventDocumentResponseDTO> results,
        long totalHits
) {
}
