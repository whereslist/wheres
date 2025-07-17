package com.whereslist.api.place.application.dto;

public record FilterRequestDTO(boolean isCommercial,
                               boolean isMobile,
                               boolean isNature,
                               boolean isResidence,
                               boolean isPublicSpace) {
}
