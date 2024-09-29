package com.whereslist.api.search;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DocumentResponseDTO(Long id, String alias, String name, String description) {
}
