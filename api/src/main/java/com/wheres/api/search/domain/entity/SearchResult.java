package com.wheres.api.search.domain.entity;

import java.util.List;

/**
 * Domain entity for search results that includes both common fields and optional entity-specific fields.
 */
public record SearchResult(
        // Common fields
        String type,
        String aliasName,
        String slug,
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
        Long followingCount,

        // Product-specific fields (optional)
        Double price,
        String currency,
        String condition,
        String productStatus,

        // Service-specific fields (optional)
        String priceUnit,
        String serviceStatus,
        String serviceMode,

        // Product-category-specific fields (optional)
        String productCategory,
        String productType,
        String productPriceUnit,
        Integer bedrooms,
        Integer areaM2,
        Integer vehicleYear,
        Integer mileageKm,
        Integer bathrooms,
        Boolean petFriendly,
        String furnished,
        Integer parkingSpots,

        // Announcement-specific fields (optional)
        String announcementType,
        String announcementStatus,
        String announcementExpiresAt,
        String announcementCreatedAt,

        // ServiceProvider-specific fields (optional)
        Integer reviewsCount,
        List<String> tags,
        String availabilityNote,
        List<SearchAvailabilityRule> availabilityRules
) {
    public SearchResult(String type, String aliasName, String slug, String photoUrl, String name, String description) {
        this(type, aliasName, slug, photoUrl, name, description,
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null,
                null, null, null, null,
                null, null, null,
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null,
                null, null, null, null);
    }

    public static SearchResult forPlace(String type, String aliasName, String photoUrl, String name,
                                         String description, String category, String address, Boolean isOpen,
                                         Float rating, String priceRange, Long followerCount,
                                         Boolean isCommercial, Boolean isNature, Boolean isPublicSpace,
                                         Boolean isMobile, Boolean isResidence, List<String> tags) {
        return new SearchResult(type, aliasName, null, photoUrl, name, description,
                category, address, isOpen, rating, priceRange,
                isCommercial, isNature, isPublicSpace, isMobile, isResidence,
                null, null, null, null, followerCount, null,
                null, null, null, null,
                null, null, null,
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null,
                null, tags, null, null);
    }

    public static SearchResult forEvent(String type, String aliasName, String photoUrl, String name,
                                         String description, String startDate, String eventType,
                                         String placeName, Boolean isHappening, Long followerCount,
                                         List<String> tags) {
        return new SearchResult(type, aliasName, null, photoUrl, name, description,
                null, null, null, null, null, null, null, null, null, null,
                startDate, eventType, placeName, isHappening, followerCount, null,
                null, null, null, null,
                null, null, null,
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null,
                null, tags, null, null);
    }

        public static SearchResult forActivity(String slug, String photoUrl, String name,
                                                                                   String description, String startDate, String placeName,
                                                                                   String address, List<String> tags) {
                return new SearchResult("activity", null, slug, photoUrl, name, description,
                                null, address, null, null, null, null, null, null, null, null,
                                startDate, null, placeName, null, null, null,
                                null, null, null, null,
                                null, null, null,
                                null, null, null, null, null, null, null, null, null, null, null,
                                null, null, null, null,
                                null, tags, null, null);
        }

    public static SearchResult forPerson(String type, String aliasName, String photoUrl, String name,
                                          String description, Long followerCount, Long followingCount) {
        return new SearchResult(type, aliasName, null, photoUrl, name, description,
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, followerCount, followingCount,
                null, null, null, null,
                null, null, null,
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null,
                null, null, null, null);
    }

    public static SearchResult forProduct(String type, String slug, String photoUrl, String name,
                                           String description, String locationLabel, Double price,
                                           String currency, String condition, String productStatus,
                                           String productCategory, String productType, String productPriceUnit,
                                           Integer bedrooms, Integer areaM2, Integer vehicleYear, Integer mileageKm,
                                           Integer bathrooms, Boolean petFriendly, String furnished, Integer parkingSpots) {
        return new SearchResult(type, null, slug, photoUrl, name, description,
                null, locationLabel, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null,
                price, currency, condition, productStatus,
                null, null, null,
                productCategory, productType, productPriceUnit, bedrooms, areaM2, vehicleYear, mileageKm,
                bathrooms, petFriendly, furnished, parkingSpots,
                null, null, null, null,
                null, null, null, null);
    }

    public static SearchResult forService(String type, String slug, String photoUrl, String name,
                                           String description, String locationLabel, Double price,
                                           String currency, String priceUnit, String serviceStatus, String serviceMode) {
        return new SearchResult(type, null, slug, photoUrl, name, description,
                null, locationLabel, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null,
                price, currency, null, null,
                priceUnit, serviceStatus, serviceMode,
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null,
                null, null, null, null);
    }

    public static SearchResult forService(String type, String slug, String photoUrl, String name,
                                           String description, String locationLabel, Double price,
                                           String currency, String priceUnit, String serviceStatus, String serviceMode, Float rating) {
        return forService(type, slug, photoUrl, name, description, locationLabel, price, currency, priceUnit, serviceStatus, serviceMode, rating, null);
    }

    public static SearchResult forService(String type, String slug, String photoUrl, String name,
                                           String description, String locationLabel, Double price,
                                           String currency, String priceUnit, String serviceStatus, String serviceMode, Float rating,
                                           List<SearchAvailabilityRule> availabilityRules) {
        return new SearchResult(type, null, slug, photoUrl, name, description,
                null, locationLabel, null, rating, null, null, null, null, null, null,
                null, null, null, null, null, null,
                price, currency, null, null,
                priceUnit, serviceStatus, serviceMode,
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null,
                null, null, null, availabilityRules);
    }

    public static SearchResult forAnnouncement(String type, String slug, String photoUrl, String name,
                                                String description, String locationLabel,
                                                String announcementType, String announcementStatus,
                                                String expiresAt, String createdAt) {
        return new SearchResult(type, null, slug, photoUrl, name, description,
                null, locationLabel, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null,
                null, null, null, null,
                null, null, null,
                null, null, null, null, null, null, null, null, null, null, null,
                announcementType, announcementStatus, expiresAt, createdAt,
                null, null, null, null);
    }

    public static SearchResult forServiceProviderProfile(String aliasName, String photoUrl, String name,
                                                       String description, Float rating, String categoryName,
                                                       Double startingPrice, String currency,
                                                       Integer reviewsCount, List<String> tags,
                                                       String availabilityNote) {
        return new SearchResult("service_provider", aliasName, null, photoUrl, name, description,
                categoryName, null, null, rating, null, null, null, null, null, null,
                null, null, null, null, null, null,
                startingPrice, currency, null, null,
                null, null, null,
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null,
                                reviewsCount, tags, availabilityNote, null);
    }
}
