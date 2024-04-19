package com.whereslist.api.address;

import org.springframework.stereotype.Component;

import com.whereslist.api.addressLine.AddressLine;

@Component
public final class AddressRequestMapper {

	public Address toAddress(AddressRequestDTO addressRequestDTO, AddressLine addressLine) {
		if (addressRequestDTO == null) {
			return null;
		}
		Address address = new Address();
		if (addressRequestDTO.addressLineRequestDTO() != null) {
			address.setAddressLine(addressLine);
		}
		if (addressRequestDTO.number() != null) {
			address.setNumber(addressRequestDTO.number());
		}
		if (addressRequestDTO.unitNumber() != null) {
			address.setUnitNumber(addressRequestDTO.unitNumber());
		}

		return address;
	}

}
