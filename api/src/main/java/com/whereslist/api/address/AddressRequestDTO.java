package com.whereslist.api.address;

import com.whereslist.api.postalCode.PostalCodeRequestDTO;

public record AddressRequestDTO(String name, String number, String unitNumber, Long districtId, PostalCodeRequestDTO postalCodeRequestDTO) {

}
