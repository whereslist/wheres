package com.whereslist.api.search;

import java.util.List;

public record SearchResponseDTO(List<DocumentResponseDTO> results, Long totalHits) {
}
