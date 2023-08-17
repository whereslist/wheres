package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.CityDTO;
import com.whereslist.api.model.City;

@Component
public class CityMapper {
	
	public CityDTO toDTO(City city) {

		if (city == null) {
			return null;
		}

		return new CityDTO(city.getId(), city.getCity());
	}

	public City toCity(CityDTO cityDTO) {
		if (cityDTO == null) {
			return null;
		}
		City city = new City();
		if (cityDTO.id() != null) {
			city.setId(cityDTO.id());
		}
		if (cityDTO.city() != null) {
			city.setCity(cityDTO.city());
		}
		return city;
	}
}
