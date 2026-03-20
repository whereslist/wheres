package com.wheres.api.feed.application.dto;

import java.util.List;

/**
 * A temporal section in the discovery feed ("now", "later_today", "this_week").
 */
public record DiscoverySectionDTO(
        String key,
        List<FeedItemResponseDTO> items
) {}
