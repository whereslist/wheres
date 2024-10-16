package com.whereslist.api.addressLine.boundary;

import com.whereslist.api.postalCode.boundary.PostalCodeRequestDTO;

public record AddressLineRequestDTO(String name, Long districtId, PostalCodeRequestDTO postalCodeRequestDTO) {

}
