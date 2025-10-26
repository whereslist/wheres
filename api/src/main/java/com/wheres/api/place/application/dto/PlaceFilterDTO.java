package com.wheres.api.place.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlaceFilterDTO(
        boolean isCommercial,
        boolean isMobile,
        boolean isNature,
        boolean isResidence,
        boolean isPublicSpace
) {
}
