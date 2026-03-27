package com.wheres.api.serviceProvider.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.review.application.dto.ReviewSummaryDTO;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;

public record ServiceProviderResponseDTO(
        String aliasName,
        String name,
        String description,
        String about,
        String categoryName,
        List<String> tags,
        List<String> galleryUrls,
        String photoUrl,
        ContactInfoDTO contactInfo,
        AddressResponseDTO address,
        Integer experienceYears,
        PriceEmbeddable startingPrice,
        List<String> languages,
        Map<String, String> socialLinks,
        String availabilityNote,
        String responseTimeNote,
        Boolean verified,
        ReviewSummaryDTO reviewSummary,
        boolean isFollowing,
        boolean isFavorite,
        long followersCount,
        Instant createdAt
) {
}
