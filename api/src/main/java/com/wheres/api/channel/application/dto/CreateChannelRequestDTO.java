package com.wheres.api.channel.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateChannelRequestDTO(
        @NotBlank @Size(max = 60) String name,
        @Size(max = 300) String description
) {}
