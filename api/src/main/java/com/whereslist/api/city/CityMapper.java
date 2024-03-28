package com.whereslist.api.city;

import org.springframework.stereotype.Component;

@Component
public class CityMapper {
	
	public CityDTO toDTO(City city) {

		if (city == null) {
			return null;
		}

		return new CityDTO(city.getId(), city.getName());
	}

	public City toCity(CityDTO cityDTO) {
		if (cityDTO == null) {
			return null;
		}
		City city = new City();
		if (cityDTO.id() != null) {
			city.setId(cityDTO.id());
		}
		if (cityDTO.name() != null) {
			city.setName(cityDTO.name());
		}
		return city;
	}
}
