package com.wheres.api.announcement.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.announcement.domain.model.AnnouncementStatus;
import com.wheres.api.announcement.domain.model.AnnouncementType;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;

import java.time.LocalDate;
import java.util.List;

public record AnnouncementResponseDTO(
        String slug,
        String ownerAliasName,
        AliasType ownerAliasType,
        String ownerPhotoUrl,
        boolean showAuthor,
        String title,
        String description,
        AnnouncementType announcementType,
        AnnouncementStatus status,
        String placeAliasName,
        String placeName,
        String addressFormatted,
        AddressResponseDTO address,
        ContactInfoDTO contactInfo,
        List<String> photoUrls,
        LocalDate expiresAt,
        LocalDate createdAt,
        LocalDate updatedAt,
        long viewCount,
        LocalDate neededFrom,
        LocalDate neededUntil
) {}
