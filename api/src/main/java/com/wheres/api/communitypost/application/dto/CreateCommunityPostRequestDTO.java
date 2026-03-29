package com.wheres.api.communitypost.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommunityPostRequestDTO(
        @NotBlank
        @Size(max = 2000)
        String content
) {
}
