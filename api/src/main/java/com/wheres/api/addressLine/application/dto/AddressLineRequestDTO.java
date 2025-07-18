package com.wheres.api.addressLine.application.dto;

import com.wheres.api.postalCode.application.dto.PostalCodeRequestDTO;

public record AddressLineRequestDTO(String name, Long districtId, PostalCodeRequestDTO postalCodeRequestDTO) {

}
