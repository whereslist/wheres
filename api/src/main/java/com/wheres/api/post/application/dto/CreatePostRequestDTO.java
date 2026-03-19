package com.wheres.api.post.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.post.domain.model.AudienceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreatePostRequestDTO(
        @NotBlank @Size(max = 2000) String content,
        String ownerAliasName,
        AudienceType audienceType,
        UUID placeId,
        String placeAliasName,
        @Valid NewAddressDTO address,
        List<String> photoUrls,
        List<String> mentionedAliasNames
) {}
