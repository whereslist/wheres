package com.whereslist.api.place;

import org.springframework.stereotype.Component;

import com.whereslist.api.address.Address;
import com.whereslist.api.category.Category;
import com.whereslist.api.shared.model.Alias;

@Component
public class PlaceRequestMapper {

	public Place toPlace(PlaceRequestDTO placeRequestDTO, Address address, Category category) {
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
		if (placeRequestDTO.addressRequestDTO() != null) {
			place.setAddress(address);
		}
		if (placeRequestDTO.phoneNumber() != null) {
			place.setPhoneNumber(placeRequestDTO.phoneNumber());
		}
		if (placeRequestDTO.categoryId() != null) {
			place.setCategory(category);
		}
		if (placeRequestDTO.filter() != null) {
			place.setFilter(placeRequestDTO.filter());
		}
		return place;
	}

}
