package com.whereslist.api.placeOwner;

import org.springframework.stereotype.Component;

@Component
public class PlaceOwnerRequestMapper {

	public PlaceOwnerRequestDTO toDTO(PlaceOwner placeOwner) {

		if (placeOwner == null) {
			return null;
		}

		return new PlaceOwnerRequestDTO(placeOwner.getPlaceId());

	}

	public PlaceOwner toPlaceOwner(PlaceOwnerRequestDTO placeOwnerRequestDTO) {

		if (placeOwnerRequestDTO == null) {
			return null;
		}

		PlaceOwner placeOwner = new PlaceOwner();

		if (placeOwnerRequestDTO.placeId() != null) {
			placeOwner.setPlaceId(placeOwnerRequestDTO.placeId());
		}

		return placeOwner;

	}

}
