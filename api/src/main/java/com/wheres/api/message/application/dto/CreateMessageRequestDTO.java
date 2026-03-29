package com.wheres.api.message.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMessageRequestDTO(
        @NotBlank @Size(max = 2000) String content
) {}
