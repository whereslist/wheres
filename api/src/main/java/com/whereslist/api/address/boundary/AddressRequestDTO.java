package com.whereslist.api.address.boundary;

import com.whereslist.api.addressLine.AddressLineRequestDTO;

public record AddressRequestDTO(String number, String unitNumber, AddressLineRequestDTO addressLineRequestDTO) {

}
