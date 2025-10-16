package com.wheres.api.search.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeneralResponseDTO(
        String type,
        String aliasName,
        String photoUrl,
        String name,
        String description) {
}
