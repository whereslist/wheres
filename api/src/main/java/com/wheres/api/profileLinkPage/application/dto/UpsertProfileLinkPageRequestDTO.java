package com.wheres.api.profileLinkPage.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpsertProfileLinkPageRequestDTO(
        @Size(max = 100) String title,
        @Size(max = 180) String subtitle,
        Boolean isPublished,
        @Valid List<UpsertProfileLinkPageItemRequestDTO> items
) {
}
