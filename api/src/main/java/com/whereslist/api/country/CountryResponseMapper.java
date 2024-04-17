package com.whereslist.api.country;

import org.springframework.stereotype.Component;

@Component
public class CountryResponseMapper {

	public CountryResponseDTO toDTO(Country country) {

		if (country == null) {
			return null;
		}

		return new CountryResponseDTO(country.getId(), country.getName());
	}

}
