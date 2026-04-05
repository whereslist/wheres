package com.wheres.api.place.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.review.application.dto.ReviewSummaryDTO;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;

import java.util.List;
import java.util.Map;

public record PlaceProfileResponseDTO(
        ProfileDTO profile,
        String aliasName,
        String about,
        String category,
        String addressFormatted,
        AddressResponseDTO address,
        boolean isOpen,
        PlaceFilterDTO filter,
        ContactInfoDTO contactInfo,
        Map<Integer, List<OpeningHour>> openingHours,
        ReviewSummaryDTO reviewSummary,
        boolean isFollowing,
        boolean isFavorite,
        long followersCount,
        ParentPlaceDTO parentPlace,
        boolean isAddressInherited
) {
}
