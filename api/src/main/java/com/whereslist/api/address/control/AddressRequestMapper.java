package com.whereslist.api.address.control;

import com.whereslist.api.address.boundary.AddressRequestDTO;
import com.whereslist.api.address.entity.Address;
import com.whereslist.api.addressLine.entity.AddressLine;
import org.springframework.stereotype.Component;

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
