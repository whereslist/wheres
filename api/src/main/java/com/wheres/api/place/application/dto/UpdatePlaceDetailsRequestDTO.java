package com.wheres.api.place.application.dto;

import java.util.UUID;

public record UpdatePlaceDetailsRequestDTO(
        String aliasName,
        String name,
        String description,
        Boolean isCommercial,
        Boolean isMobile,
        Boolean isNature,
        Boolean isResidence,
        Boolean isPublicSpace,
        UUID categoryId
) {
}
