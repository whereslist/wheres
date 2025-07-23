package com.wheres.api.person.application.dto;

import com.wheres.api.shared.validation.annotation.ValidAlias;

public record UpdatePersonDetailsRequestDTO(
        String name,
        String description,
        @ValidAlias String aliasName
) {
}
