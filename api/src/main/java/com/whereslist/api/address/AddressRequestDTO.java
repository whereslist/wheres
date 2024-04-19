package com.whereslist.api.address;

import com.whereslist.api.addressLine.AddressLineRequestDTO;

public record AddressRequestDTO(String number, String unitNumber, AddressLineRequestDTO addressLineRequestDTO) {

}
