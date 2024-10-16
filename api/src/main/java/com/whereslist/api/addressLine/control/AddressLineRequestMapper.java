package com.whereslist.api.addressLine.control;

import com.whereslist.api.addressLine.boundary.AddressLineRequestDTO;
import com.whereslist.api.addressLine.entity.AddressLine;
import com.whereslist.api.district.entity.District;
import com.whereslist.api.postalCode.entity.PostalCode;
import org.springframework.stereotype.Component;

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
