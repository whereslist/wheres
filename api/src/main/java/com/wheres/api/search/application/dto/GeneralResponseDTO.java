package com.wheres.api.search.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Extended search result DTO that includes base fields plus optional entity-specific fields.
 * Entity-specific fields are only included when they have non-null values.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GeneralResponseDTO(
        // Base fields (always present)
        String type,
        String aliasName,
        String photoUrl,
        String name,
        String description,

        // Place-specific fields (optional)
        String category,
        String address,
        Boolean isOpen,
        Float rating,
        String priceRange,
        Boolean isCommercial,
        Boolean isNature,
        Boolean isPublicSpace,
        Boolean isMobile,
        Boolean isResidence,

        // Event-specific fields (optional)
        String startDate,
        String eventType,
        String placeName,
        Boolean isHappening,

        // Person-specific fields (optional)
        Long followerCount,
        Long followingCount
) {
    /**
     * Constructor for base fields only (backward compatibility).
     */
    public GeneralResponseDTO(String type, String aliasName, String photoUrl, String name, String description) {
        this(type, aliasName, photoUrl, name, description, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
    }

    /**
     * Factory method for place results.
     */
    public static GeneralResponseDTO forPlace(String type, String aliasName, String photoUrl, String name,
                                               String description, String category, String address, Boolean isOpen,
                                               Float rating, String priceRange, Long followerCount,
                                               Boolean isCommercial, Boolean isNature, Boolean isPublicSpace,
                                               Boolean isMobile, Boolean isResidence) {
        return new GeneralResponseDTO(type, aliasName, photoUrl, name, description, category, address, isOpen, rating, priceRange, isCommercial, isNature, isPublicSpace, isMobile, isResidence, null, null, null, null, followerCount, null);
    }

    /**
     * Factory method for event results.
     */
    public static GeneralResponseDTO forEvent(String type, String aliasName, String photoUrl, String name,
                                               String description, String startDate, String eventType,
                                               String placeName, Boolean isHappening, Long followerCount) {
        return new GeneralResponseDTO(type, aliasName, photoUrl, name, description, null, null, null, null, null, null, null, null, null, null, startDate, eventType, placeName, isHappening, followerCount, null);
    }

    /**
     * Factory method for person results.
     */
    public static GeneralResponseDTO forPerson(String type, String aliasName, String photoUrl, String name,
                                                String description, Long followerCount, Long followingCount) {
        return new GeneralResponseDTO(type, aliasName, photoUrl, name, description, null, null, null, null, null, null, null, null, null, null, null, null, null, null, followerCount, followingCount);
    }
}
