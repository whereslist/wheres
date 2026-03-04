package com.wheres.api.announcement.application.dto;

import com.wheres.api.announcement.domain.model.AnnouncementStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeAnnouncementStatusRequestDTO(
        @NotNull AnnouncementStatus status
) {}
