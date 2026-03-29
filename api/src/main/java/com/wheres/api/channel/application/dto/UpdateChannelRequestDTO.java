package com.wheres.api.channel.application.dto;

import jakarta.validation.constraints.Size;

public record UpdateChannelRequestDTO(
        @Size(max = 60) String name,
        @Size(max = 300) String description
) {}
