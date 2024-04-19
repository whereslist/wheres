package com.whereslist.api.addressLine;

import org.springframework.stereotype.Component;

import com.whereslist.api.district.District;
import com.whereslist.api.postalCode.PostalCode;

@Component
public record AddressLineRequestMapper() {

	public AddressLine toAddressLine(AddressLineRequestDTO addressLineRequestDTO, District district,
			PostalCode postalCode) {

		if (addressLineRequestDTO == null) {
			return null;
		}

		AddressLine addressLine = new AddressLine();
		if (addressLineRequestDTO.name() != null) {
			addressLine.setName(addressLineRequestDTO.name());
		}
		if (addressLineRequestDTO.districtId() != null) {
			addressLine.setDistrict(district);
		}
		if (addressLineRequestDTO.postalCodeRequestDTO() != null) {
			addressLine.setPostalCode(postalCode);
		}
		addressLine.setRevised(false);

		return addressLine;
	}

}
