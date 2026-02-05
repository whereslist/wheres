package com.wheres.api.place.application.dto;

/**
 * DTO for representing a parent place reference.
 * Used when a place is located inside another place (e.g., store in a mall).
 */
public record ParentPlaceDTO(
        String aliasName,
        String name,
        String addressFormatted
) {
}
