package com.wheres.api.search.application.dto;

import java.util.List;

public record SearchGeneralResponseDTO(
        List<GeneralResponseDTO> results,
        Long totalHits,
        boolean featured
) {
    public SearchGeneralResponseDTO(List<GeneralResponseDTO> results, Long totalHits) {
        this(results, totalHits, false);
    }
}
