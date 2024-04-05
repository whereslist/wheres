package com.whereslist.api.place;

import org.springframework.stereotype.Component;

import com.whereslist.api.shared.model.Alias;

@Component
public class PlaceRequestMapper {

	public PlaceRequestDTO toDTO(Place place) {

		if (place == null) {
			return null;
		}

		return new PlaceRequestDTO(place.getAlias().getAliasName(), place.getName(), place.getPhoto(),
				place.getAddress(), place.getPhoneNumber(), place.getCategory(), place.getFilter());

	}

	public Place toPlace(PlaceRequestDTO placeRequestDTO) {
		if (placeRequestDTO == null) {
			return null;
		}

		Place place = new Place();

		if (placeRequestDTO.alias() != null) {
			place.setAlias(new Alias(placeRequestDTO.alias()));
		}
		if (placeRequestDTO.name() != null) {
			place.setName(placeRequestDTO.name());
		}
		if (placeRequestDTO.photo() != null) {
			place.setPhoto(placeRequestDTO.photo());
		}
		if (placeRequestDTO.address() != null) {
			place.setAddress(placeRequestDTO.address());
		}
		if (placeRequestDTO.phoneNumber() != null) {
			place.setPhoneNumber(placeRequestDTO.phoneNumber());
		}
		if (placeRequestDTO.category() != null) {
			place.setCategory(placeRequestDTO.category());
		}
		if (placeRequestDTO.filter() != null) {
			place.setFilter(placeRequestDTO.filter());
		}
		return place;
	}

}
