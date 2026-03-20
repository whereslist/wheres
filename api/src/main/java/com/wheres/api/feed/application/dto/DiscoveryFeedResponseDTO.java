package com.wheres.api.feed.application.dto;

import java.util.List;

/**
 * Response for the discovery feed ("O que fazer").
 * Groups nearby activities, events, and open places into temporal sections.
 */
public record DiscoveryFeedResponseDTO(
        List<DiscoverySectionDTO> sections
) {}
