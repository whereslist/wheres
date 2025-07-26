package com.wheres.api.addressLine.application.dto;

import com.wheres.api.postalCode.application.dto.PostalCodeDTO;

public record AddressLineDTO(
        String name,
        Long districtId,
        PostalCodeDTO postalCode
) {
}
