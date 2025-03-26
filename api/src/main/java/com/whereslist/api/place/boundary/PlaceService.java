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

    boolean isOpen(String aliasName);

    List<PlaceResponseDTO> getPlacesByPlaceOwner();

    List<OpeningHour> getOpeningHoursByPlace(String aliasName);

    List<ClosedDay> getClosedDaysByPlace(String aliasName);

    City findCityByPlace(String aliasName);

    Address getAddressByPlace(String aliasName);

    Category getCategoryByPlace(String aliasName);

    String getPhotoUrlByPlace(String aliasName);

    void create(PlaceCreateRequestDTO placeCreateRequestDTO);

    void updateName(String aliasName, String name);

    void updateAlias(String aliasName, String aliasNameUpdated);

    void updateFilter(String aliasName, FilterRequestDTO filterRequestDTO);

    void updateCategory(String aliasName, Long categoryId);

    String uploadPhoto(String aliasName, MultipartFile file);

    String removePhoto(String aliasName);

    boolean delete(Long placeId);

}
