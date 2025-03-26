package com.whereslist.api.place.boundary;

import com.whereslist.api.address.entity.Address;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.openingHour.entity.OpeningHour;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PlaceService {

    PlaceResponseDTO findByAliasName(String aliasName);

    boolean isAliasNameExists(String aliasName);

    boolean isOpen(String aliasName);

    List<PlaceResponseDTO> getPlacesByPlaceOwner();

    List<OpeningHour> getOpeningHoursByPlace(String aliasName);

    List<ClosedDay> getClosedDaysByPlace(String aliasName);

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
