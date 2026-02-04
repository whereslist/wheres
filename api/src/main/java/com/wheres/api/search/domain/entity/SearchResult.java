package com.wheres.api.search.domain.entity;

/**
 * Domain entity for search results that includes both common fields and optional entity-specific fields.
 */
public record SearchResult(
        // Common fields
        String type,
        String aliasName,
        String photoUrl,
        String name,
        String description,

        // Place-specific fields (optional)
        String category,
        String address,
        Boolean isOpen,
        Integer rating,
        String priceRange,

        // Event-specific fields (optional)
        String startDate,
        String placeName,
        Boolean isHappening,

        // Person-specific fields (optional)
        Long followerCount,
        Long followingCount
) {
    /**
     * Constructor for basic results (backward compatibility).
     */
    public SearchResult(String type, String aliasName, String photoUrl, String name, String description) {
        this(type, aliasName, photoUrl, name, description, null, null, null, null, null, null, null, null, null, null);
    }

    /**
     * Factory method for place results.
     */
    public static SearchResult forPlace(String type, String aliasName, String photoUrl, String name,
                                         String description, String category, String address, Boolean isOpen,
                                         Integer rating, String priceRange, Long followerCount) {
        return new SearchResult(type, aliasName, photoUrl, name, description, category, address, isOpen, rating, priceRange, null, null, null, followerCount, null);
    }

    /**
     * Factory method for event results.
     */
    public static SearchResult forEvent(String type, String aliasName, String photoUrl, String name,
                                         String description, String startDate, String placeName, Boolean isHappening, Long followerCount) {
        return new SearchResult(type, aliasName, photoUrl, name, description, null, null, null, null, null, startDate, placeName, isHappening, followerCount, null);
    }

    /**
     * Factory method for person results.
     */
    public static SearchResult forPerson(String type, String aliasName, String photoUrl, String name,
                                          String description, Long followerCount, Long followingCount) {
        return new SearchResult(type, aliasName, photoUrl, name, description, null, null, null, null, null, null, null, null, followerCount, followingCount);
    }
}
