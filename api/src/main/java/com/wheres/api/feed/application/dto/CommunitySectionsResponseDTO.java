package com.wheres.api.feed.application.dto;

import java.util.List;

/**
 * Response DTO for the sectioned community feed.
 * Contains a hero item and thematic sections.
 */
public record CommunitySectionsResponseDTO(
        FeedItemResponseDTO hero,
        List<CommunitySectionDTO> sections
) {}
