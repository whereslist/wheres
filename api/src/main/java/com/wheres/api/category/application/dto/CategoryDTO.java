package com.wheres.api.category.application.dto;

import java.util.UUID;

public record CategoryDTO(
        UUID id,
        String name
) {
}
