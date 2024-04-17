package com.whereslist.api.city;

import org.springframework.stereotype.Component;

@Component
public class CityResponseMapper {

	public CityResponseDTO toDTO(City city) {

		if (city == null) {
			return null;
		}

		return new CityResponseDTO(city.getId(), city.getName());
	}

}
