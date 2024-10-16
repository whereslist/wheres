package com.whereslist.api.postalCode.control;

import com.whereslist.api.country.entity.Country;
import com.whereslist.api.postalCode.boundary.PostalCodeRequestDTO;
import com.whereslist.api.postalCode.entity.PostalCode;
import org.springframework.stereotype.Component;

@Component
public class postalCodeRequestMapper {
	
	public PostalCodeRequestDTO toDTO(PostalCode postalCode) {
		if (postalCode == null) {
			return null;
		}
		return new PostalCodeRequestDTO(postalCode.getCode(), postalCode.getCountry().getId());
	}

	public PostalCode toPostalCode(PostalCodeRequestDTO postalCodeRequestDTO, Country country) {

		if (postalCodeRequestDTO == null) {
			return null;
		}
		PostalCode postalCode = new PostalCode();

		if (postalCodeRequestDTO.code() != null) {
			postalCode.setCode(postalCodeRequestDTO.code());
		}
		if (postalCodeRequestDTO.countryId() != null) {
			postalCode.setCountry(country);
		}
		return postalCode;
	}
}
