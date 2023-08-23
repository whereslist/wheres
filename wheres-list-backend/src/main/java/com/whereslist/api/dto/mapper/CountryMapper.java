package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.CountryDTO;
import com.whereslist.api.model.Country;

@Component
public class CountryMapper {

	public CountryDTO toDTO(Country country) {

		if (country == null) {
			return null;
		}

		return new CountryDTO(country.getId(), country.getName());
	}

	public Country toCountry(CountryDTO countryDTO) {
		if (countryDTO == null) {
			return null;
		}
		Country country = new Country();
		if (countryDTO.id() != null) {
			country.setId(countryDTO.id());
		}
		if (countryDTO.name() != null) {
			country.setName(countryDTO.name());
		}
		return country;
	}

}
