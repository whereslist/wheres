package com.wheres.api.place.application.dto;

public record UpdatePlaceDetailsRequestDTO(
        String aliasName,
        String name,
        String description,
        boolean isCommercial,
        boolean isMobile,
        boolean isNature,
        boolean isResidence,
        boolean isPublicSpace,
        Long categoryId
) {
}
