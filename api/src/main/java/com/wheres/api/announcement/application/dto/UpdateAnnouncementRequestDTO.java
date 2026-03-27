package com.wheres.api.announcement.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.announcement.domain.model.AnnouncementType;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record UpdateAnnouncementRequestDTO(
        String title,
        String description,
        AnnouncementType announcementType,
        String ownerAliasName,
        UUID placeId,
        String placeAliasName,
        @Valid NewAddressDTO address,
        ContactInfoDTO contactInfo,
        Boolean showAuthor,
        Boolean listedOnProfile,
        List<String> photoUrls,
        LocalDate neededFrom,
        LocalDate neededUntil
) {}
