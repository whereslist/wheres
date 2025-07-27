package com.wheres.api.person.application.dto;

public record UpdatePersonDetailsRequestDTO(
        String name,
        String description,
        String aliasName
) {
}
