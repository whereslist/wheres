package com.whereslist.api.search;

import java.util.List;

public record SearchResultDTO(List<DocumentResponseDTO> results, Long totalHits) {
}
