package com.wheres.api.search.domain.entity;

import java.util.List;

public record SearchPlaceResult(
        String type,
        String aliasName,
        String photoUrl,
        String name,
        String description,
        String address,
        String category,
        Float rating,
        String priceRange,
        Long followerCount,
        Boolean isCommercial,
        Boolean isNature,
        Boolean isPublicSpace,
        Boolean isMobile,
        Boolean isResidence,
        List<String> tags
) {}