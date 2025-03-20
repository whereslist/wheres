package com.whereslist.api.place.boundary;

import com.whereslist.api.address.entity.Address;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.openingHour.entity.OpeningHour;
import com.whereslist.api.place.entity.Place;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface PlaceService {

    PlaceResponseDTO findByAliasName(String aliasName);

    boolean isAliasNameExists(String aliasName);

    Optional<Place> findById(Long placeId);

    boolean isOpen(Long placeId);

    List<Place> getPlacesByPlaceOwner();

    List<OpeningHour> getOpeningHoursByPlaceId(Long placeId);

    List<ClosedDay> getClosedDaysByPlaceId(Long placeId);

    Optional<City> findCityByPlaceId(Long placeId);

    Address getAddressByPlaceId(Long placeId);

    Category getCategoryByPlaceId(Long placeId);

    String getPhotoUrlByPlaceId(Long placeId);

    void create(PlaceCreateRequestDTO placeCreateRequestDTO);

    void updateName(Long placeId, String name);

    void updateAlias(Long placeId, String aliasName);

    void updateFilter(Long placeId, FilterRequestDTO filterRequestDTO);

    void updateCategory(Long placeId, Long categoryId);

    String uploadPhoto(Long placeId, MultipartFile file);

    String removePhoto(Long placeId);

    boolean delete(Long placeId);

}
