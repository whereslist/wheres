package com.whereslist.api.place;

import org.springframework.stereotype.Component;

import com.whereslist.api.address.Address;
import com.whereslist.api.alias.Alias;
import com.whereslist.api.category.Category;
import com.whereslist.api.shared.model.PhoneNumber;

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
		if (placeRequestDTO.addressRequestDTO() != null) {
			place.setAddress(address);
		}
		if (placeRequestDTO.phoneNumber() != null) {
			PhoneNumber phoneNumber = new PhoneNumber(placeRequestDTO.countryCode(), placeRequestDTO.phoneNumber());
			place.setPhoneNumber(phoneNumber);
		}
		if (placeRequestDTO.categoryId() != null) {
			place.setCategory(category);
		}
		place.getFilter().setCommercial(placeRequestDTO.isCommercial());
		place.getFilter().setMobile(placeRequestDTO.isMobile());
		place.getFilter().setNature(placeRequestDTO.isNature());
		place.getFilter().setResidence(placeRequestDTO.isResidence());
		place.getFilter().setPublicSpace(placeRequestDTO.isPublicSpace());
		return place;
	}

}
