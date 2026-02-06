package com.wheres.api.search.domain.entity;

public record SearchPlaceResult(
        String type,
        String aliasName,
        String photoUrl,
        String name,
        String address,
        String category,
        Integer rating,
        String priceRange,
        Long followerCount,
        Boolean isCommercial,
        Boolean isNature,
        Boolean isPublicSpace,
        Boolean isMobile,
        Boolean isResidence
) {}