package com.wheres.api.search.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EventDocumentResponseDTO(
        String aliasName,
        String name,
        String address,
        String photoUrl
) {
}
