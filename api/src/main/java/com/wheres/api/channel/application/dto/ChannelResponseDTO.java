package com.wheres.api.channel.application.dto;

import java.time.Instant;

public record ChannelResponseDTO(
        String slug,
        String name,
        String description,
        int position,
        boolean isDefault,
        long topicCount,
        Instant createdAt
) {}
