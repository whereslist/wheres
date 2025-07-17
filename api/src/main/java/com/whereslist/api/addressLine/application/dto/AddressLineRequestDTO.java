package com.whereslist.api.addressLine.application.dto;

import com.whereslist.api.postalCode.application.dto.PostalCodeRequestDTO;

public record AddressLineRequestDTO(String name, Long districtId, PostalCodeRequestDTO postalCodeRequestDTO) {

}
