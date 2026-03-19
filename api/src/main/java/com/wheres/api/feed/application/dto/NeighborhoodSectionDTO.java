package com.wheres.api.feed.application.dto;

import java.util.List;

/**
 * A thematic section in the neighborhood feed (e.g., "happening_now", "new_nearby", "trending", "local_favorites").
 */
public record NeighborhoodSectionDTO(
        String key,
        List<FeedItemResponseDTO> items
) {}
