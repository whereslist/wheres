package com.wheres.api.place.application.dto;

public record PlaceFilterDTO(
        boolean isCommercial,
        boolean isMobile,
        boolean isNature,
        boolean isResidence,
        boolean isPublicSpace
) {
}
