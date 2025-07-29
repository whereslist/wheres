package com.whereslist.api.city.control;

import com.whereslist.api.city.boundary.CityResponseDTO;
import com.whereslist.api.city.entity.City;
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
