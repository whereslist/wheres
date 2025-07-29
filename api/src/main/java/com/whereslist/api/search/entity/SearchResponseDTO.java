package com.whereslist.api.search.entity;

import java.util.List;

public record SearchResponseDTO(List<DocumentResponseDTO> results, Long totalHits) {
}
