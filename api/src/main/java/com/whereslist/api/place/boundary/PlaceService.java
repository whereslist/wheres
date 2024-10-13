package com.whereslist.api.place.boundary;

import com.whereslist.api.address.entity.Address;
import com.whereslist.api.category.Category;
import com.whereslist.api.city.City;
import com.whereslist.api.closedDays.ClosedDay;
import com.whereslist.api.openingHour.OpeningHour;
import com.whereslist.api.place.entity.Place;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.Optional;

public interface PlaceService {

    PlaceResponseDTO findByAliasName(String aliasName);

    Optional<Place> findById(@NonNull Long placeId);

    boolean isOpen(Long placeId);

    List<Place> getPlacesOfPlaceOwner();

    List<OpeningHour> getOpeningHoursByPlaceId(Long placeId);

    List<ClosedDay> getClosedDaysByPlaceId(Long placeId);

    Optional<City> findCityByPlaceId(Long placeId);

    Address getAddressByPlaceId(Long placeId);

    Category getCategoryByPlaceId(Long placeId);

    void create(PlaceCreateRequestDTO placeCreateRequestDTO);

    boolean delete(@NonNull Long placeId);

}
