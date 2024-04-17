package com.whereslist.api.address;

import org.springframework.stereotype.Component;

import com.whereslist.api.district.District;
import com.whereslist.api.postalCode.PostalCode;

@Component
public final class AddressRequestMapper {

	public Address toAddress(AddressRequestDTO addressRequestDTO, District district, PostalCode postalCode) {
		if (addressRequestDTO == null) {
			return null;
		}
		Address address = new Address();
		if (addressRequestDTO.name() != null) {
			address.setName(addressRequestDTO.name());
		}
		if (addressRequestDTO.number() != null) {
			address.setNumber(addressRequestDTO.number());
		}
		if (addressRequestDTO.unitNumber() != null) {
			address.setUnitNumber(addressRequestDTO.unitNumber());
		}
		if (addressRequestDTO.districtId() != null) {
			address.setDistrict(district);
		}
		if (addressRequestDTO.postalCodeRequestDTO() != null) {
			address.setPostalCode(postalCode);
		}
		return address;
	}

}
