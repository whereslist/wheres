package com.wheres.api.street.application.dto;

import com.wheres.api.postalCode.application.dto.PostalCodeDTO;

public record StreetDTO(
        String name,
        Long localityId,
        PostalCodeDTO postalCode
) {
}
