package com.whereslist.api.address.application.dto;

import com.whereslist.api.addressLine.application.dto.AddressLineRequestDTO;

public record AddressRequestDTO(String number,
                                String unitNumber,
                                AddressLineRequestDTO addressLineRequestDTO) {

}
