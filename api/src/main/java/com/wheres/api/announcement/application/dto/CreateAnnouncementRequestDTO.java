package com.wheres.api.announcement.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.announcement.domain.model.AnnouncementType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateAnnouncementRequestDTO(
        @NotBlank String title,
        String description,
        AnnouncementType announcementType,
        String ownerAliasName,
        UUID placeId,
        String placeAliasName,
        @Valid NewAddressDTO address,
        String contactPhone,
        String contactEmail,
        boolean showAuthor,
        boolean listedOnProfile,
        List<String> photoUrls,
        LocalDate neededFrom,
        LocalDate neededUntil
) {}
