package com.wheres.api.post.application.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdatePostRequestDTO(
        @Size(max = 2000) String content,
        List<String> mentionedAliasNames
) {}
