package com.wheres.api.country.application.dto;

import java.util.UUID;

public record CountryResponseDTO(
        UUID id,
        String name
) {
}