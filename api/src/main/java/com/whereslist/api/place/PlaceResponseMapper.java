package com.whereslist.api.place;

import org.springframework.stereotype.Component;

@Component
public class PlaceResponseMapper {

	public PlaceResponseDTO toDTO(Place place) {
		if (place == null) {
			return null;
		}
		return new PlaceResponseDTO(place.getId(), place.getName(), place.getAlias().getAliasName(), place.getDescription());
	}

}
