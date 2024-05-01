package com.whereslist.api.place;

import org.springframework.stereotype.Component;

import com.whereslist.api.address.Address;
import com.whereslist.api.alias.Alias;
import com.whereslist.api.category.Category;

@Component
public class PlaceRequestMapper {

	public Place toPlace(PlaceRequestDTO placeRequestDTO, Alias alias, Address address, Category category) {
		if (placeRequestDTO == null) {
			return null;
		}

		Place place = new Place();

		if (placeRequestDTO.aliasRequestDTO() != null) {
			place.setAlias(alias);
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
