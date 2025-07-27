package com.wheres.api.address.application.dto;

import com.wheres.api.addressLine.application.dto.AddressLineDTO;

public record AddressDTO(
        String number,
        String unitNumber,
        AddressLineDTO addressLine
) {

}
