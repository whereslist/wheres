package com.whereslist.api.addressType;

import org.springframework.stereotype.Component;

@Component
public class AddressTypeResponseMapper {

	public AddressTypeResponseDTO toDTO(AddressType addressType) {
		if (addressType == null) {
			return null;
		}

		return new AddressTypeResponseDTO(addressType.getId(), addressType.getName());

	}

}