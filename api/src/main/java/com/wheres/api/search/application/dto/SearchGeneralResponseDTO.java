package com.wheres.api.search.application.dto;

import java.util.List;

public record SearchGeneralResponseDTO(
        List<GeneralResponseDTO> results,
        Long totalHits
) {
}
