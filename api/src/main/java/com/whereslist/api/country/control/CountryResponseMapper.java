package com.whereslist.api.country.control;

import com.whereslist.api.country.entity.Country;
import com.whereslist.api.country.boundary.CountryResponseDTO;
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
