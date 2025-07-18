package com.wheres.api.address.application.dto;

import com.wheres.api.addressLine.application.dto.AddressLineRequestDTO;

public record AddressRequestDTO(String number,
                                String unitNumber,
                                AddressLineRequestDTO addressLineRequestDTO) {

}
