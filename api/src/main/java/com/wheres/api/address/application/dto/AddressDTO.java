package com.wheres.api.address.application.dto;

import com.wheres.api.street.application.dto.StreetDTO;

public record AddressDTO(
        String number,
        String unitNumber,
        StreetDTO street
) {

}
