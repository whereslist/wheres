package com.wheres.api.feed.application.dto;

import java.util.List;

/**
 * A thematic section in the community feed (e.g., "happening_now", "new_nearby", "trending", "local_favorites").
 */
public record CommunitySectionDTO(
        String key,
        List<FeedItemResponseDTO> items
) {}
