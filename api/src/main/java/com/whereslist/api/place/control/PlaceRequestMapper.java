package com.whereslist.api.place.control;

import com.whereslist.api.address.Address;
import com.whereslist.api.alias.Alias;
import com.whereslist.api.category.Category;
import com.whereslist.api.closedDays.ClosedDay;
import com.whereslist.api.openingHour.OpeningHour;
import com.whereslist.api.elasticsearch.place.PlaceDocument;
import com.whereslist.api.place.boundary.PlaceRequestDTO;
import com.whereslist.api.place.entity.Place;
import com.whereslist.api.shared.model.PhoneNumber;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlaceRequestMapper {

    public Place toPlace(PlaceRequestDTO placeRequestDTO, Alias alias, Address address, Category category,
                         List<OpeningHour> openingHours, List<ClosedDay> closedDays) {

        if (placeRequestDTO == null) {
            return null;
        }

        if (!placeRequestDTO.agrees()) {
            return null;
        }

        Place place = new Place();

        if (placeRequestDTO.placeAlias() != null) {
            place.setAlias(alias);
        }
        if (placeRequestDTO.name() != null) {
            place.setName(placeRequestDTO.name());
        }
        if (placeRequestDTO.address() != null) {
            place.setAddress(address);
        }
        if (placeRequestDTO.phoneNumber() != null) {
            PhoneNumber phoneNumber = new PhoneNumber(placeRequestDTO.countryCode(), placeRequestDTO.phoneNumber());
            place.setPhoneNumber(phoneNumber);
        }
        if (placeRequestDTO.categoryId() != null) {
            place.setCategory(category);
        }
        if (placeRequestDTO.openingHours() != null) {
            place.getInformation().getWeeklyOpeningHours().setOpeningHours(openingHours);
        }
        if (placeRequestDTO.closedDays() != null) {
            place.getInformation().getWeeklyClosedDays().setClosedDays(closedDays);
        }
        place.getFilter().setCommercial(placeRequestDTO.isCommercial());
        place.getFilter().setMobile(placeRequestDTO.isMobile());
        place.getFilter().setNature(placeRequestDTO.isNature());
        place.getFilter().setResidence(placeRequestDTO.isResidence());
        place.getFilter().setPublicSpace(placeRequestDTO.isPublicSpace());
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
