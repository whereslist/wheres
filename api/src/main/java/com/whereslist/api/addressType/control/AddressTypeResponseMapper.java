package com.whereslist.api.addressType.control;

import com.whereslist.api.addressType.entity.AddressType;
import com.whereslist.api.addressType.boundary.AddressTypeResponseDTO;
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