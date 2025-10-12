package com.wheres.api.nationality.application.dto;

import java.util.UUID;

public record NationalityDTO(
        UUID id,
        String name
) {
}