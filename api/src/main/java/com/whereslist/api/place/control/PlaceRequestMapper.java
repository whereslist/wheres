package com.whereslist.api.place.control;

import com.whereslist.api.address.entity.Address;
import com.whereslist.api.alias.entity.Alias;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.openingHour.entity.OpeningHour;
import com.whereslist.api.elasticsearch.place.PlaceDocument;
import com.whereslist.api.place.boundary.PlaceCreateRequestDTO;
import com.whereslist.api.place.entity.Place;
import com.whereslist.api.shared.model.PhoneNumber;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlaceRequestMapper {

    public Place toPlace(PlaceCreateRequestDTO placeCreateRequestDTO, Alias alias, Address address, Category category,
                         List<OpeningHour> openingHours, List<ClosedDay> closedDays) {

        if (placeCreateRequestDTO == null) {
            return null;
        }

        if (!placeCreateRequestDTO.agrees()) {
            return null;
        }

        Place place = new Place();

        if (placeCreateRequestDTO.placeAlias() != null) {
            place.setAlias(alias);
        }
        if (placeCreateRequestDTO.name() != null) {
            place.setName(placeCreateRequestDTO.name());
        }
        if (placeCreateRequestDTO.address() != null) {
            place.setAddress(address);
        }
        if (placeCreateRequestDTO.phoneNumber() != null) {
            PhoneNumber phoneNumber = new PhoneNumber(placeCreateRequestDTO.countryCode(), placeCreateRequestDTO.phoneNumber());
            place.setPhoneNumber(phoneNumber);
        }
        if (placeCreateRequestDTO.categoryId() != null) {
            place.setCategory(category);
        }
        if (placeCreateRequestDTO.openingHours() != null) {
            place.getInformation().getWeeklyOpeningHours().setOpeningHours(openingHours);
        }
        if (placeCreateRequestDTO.closedDays() != null) {
            place.getInformation().getWeeklyClosedDays().setClosedDays(closedDays);
        }
        place.getFilter().setCommercial(placeCreateRequestDTO.isCommercial());
        place.getFilter().setMobile(placeCreateRequestDTO.isMobile());
        place.getFilter().setNature(placeCreateRequestDTO.isNature());
        place.getFilter().setResidence(placeCreateRequestDTO.isResidence());
        place.getFilter().setPublicSpace(placeCreateRequestDTO.isPublicSpace());
        return place;
    }

    public PlaceDocument toPlaceDocument(Place place) {
        if (place == null) {
            return null;
        }
        PlaceDocument placeDocument = new PlaceDocument();
        placeDocument.setId(place.getId());
        placeDocument.setAlias(place.getAlias().getAliasName());
        placeDocument.setName(place.getName());
        placeDocument.setDescription(place.getDescription());
        return placeDocument;
    }

}
