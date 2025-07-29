package com.whereslist.api.place.boundary;

public record FilterRequestDTO(boolean isCommercial, boolean isMobile, boolean isNature, boolean isResidence, boolean isPublicSpace) {
}
