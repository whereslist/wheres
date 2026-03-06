package com.wheres.api.announcement.application.dto;

import com.wheres.api.announcement.domain.model.AnnouncementStatus;
import com.wheres.api.announcement.domain.model.AnnouncementType;

import java.time.LocalDate;

/**
 * Lightweight DTO for announcement listing/card views.
 * Contains only the fields needed to render an announcement card.
 */
public record AnnouncementSummaryDTO(
        String slug,
        String title,
        String photoUrl,
        AnnouncementType announcementType,
        AnnouncementStatus status,
        String addressFormatted,
        LocalDate createdAt,
        LocalDate neededFrom,
        LocalDate neededUntil
) {}
