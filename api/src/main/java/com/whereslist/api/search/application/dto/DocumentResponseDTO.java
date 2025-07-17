package com.whereslist.api.search.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DocumentResponseDTO(
        Long id,
        String alias,
        String name,
        String description) {
}
