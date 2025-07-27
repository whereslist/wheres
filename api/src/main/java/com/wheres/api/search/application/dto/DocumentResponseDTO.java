package com.wheres.api.search.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DocumentResponseDTO(
        Long id,
        String aliasName,
        String name,
        String description) {
}
