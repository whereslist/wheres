package com.wheres.api.region.application.dto;

import java.util.UUID;

public record RegionDTO(
        UUID id,
        String name
) {
}
