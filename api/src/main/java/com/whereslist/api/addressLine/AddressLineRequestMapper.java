package com.whereslist.api.addressLine;

import org.springframework.stereotype.Component;

import com.whereslist.api.addressType.AddressType;

@Component
public record AddressLineRequestMapper() {

	AddressLineRequestDTO toDTO(AddressLine addressLine) {
		if (addressLine == null) {
			return null;
		}
		return new AddressLineRequestDTO(addressLine.getName(), addressLine.getNumber());
	}

	public AddressLine toAddressLine(AddressType addressType, AddressLineRequestDTO addressLineRequestDTO) {

		if (addressLineRequestDTO == null) {
			return null;
		}

		AddressLine addressLine = new AddressLine();
		if (addressLineRequestDTO.name() != null) {
			addressLine.setName(addressLineRequestDTO.name());
		}
		if (addressLineRequestDTO.number() != null) {
			addressLine.setNumber(addressLineRequestDTO.number());
		}

		return addressLine;
	}

}
