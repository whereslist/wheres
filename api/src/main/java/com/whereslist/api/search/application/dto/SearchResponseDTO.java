package com.whereslist.api.search.application.dto;

import java.util.List;

public record SearchResponseDTO(
        List<DocumentResponseDTO> results,
        Long totalHits
) {
}
