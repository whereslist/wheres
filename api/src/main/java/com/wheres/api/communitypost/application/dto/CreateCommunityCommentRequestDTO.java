package com.wheres.api.communitypost.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommunityCommentRequestDTO(
        @NotBlank @Size(max = 500) String content
) {
}
