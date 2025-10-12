package com.wheres.api.country.application.dto;

import java.util.UUID;

public record CountryDTO(
        UUID id,
        String name
) {
}
