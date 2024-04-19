package com.whereslist.api.addressLine;

import com.whereslist.api.postalCode.PostalCodeRequestDTO;

public record AddressLineRequestDTO(String name, Long districtId, PostalCodeRequestDTO postalCodeRequestDTO) {

}
