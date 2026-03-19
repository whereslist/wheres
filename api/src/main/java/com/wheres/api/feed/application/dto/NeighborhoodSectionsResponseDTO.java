package com.wheres.api.feed.application.dto;

import java.util.List;

/**
 * Response DTO for the sectioned neighborhood feed.
 * Contains a hero item and thematic sections.
 */
public record NeighborhoodSectionsResponseDTO(
        FeedItemResponseDTO hero,
        List<NeighborhoodSectionDTO> sections
) {}
