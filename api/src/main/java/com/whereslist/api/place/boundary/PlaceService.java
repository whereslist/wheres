package com.whereslist.api.place.boundary;

import com.whereslist.api.address.entity.Address;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.openingHour.entity.OpeningHour;
import com.whereslist.api.place.entity.Place;
import com.whereslist.api.shared.boundary.BaseProfileService;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PlaceService extends BaseProfileService<PlaceResponseDTO> {

    boolean isOpen(String aliasName);

    List<PlaceResponseDTO> getPlacesByPlaceOwner();

    List<OpeningHour> getOpeningHoursByPlace(String aliasName);

    List<ClosedDay> getClosedDaysByPlace(String aliasName);

    Address getAddressByPlace(String aliasName);

    Category getCategoryByPlace(String aliasName);

    String getPhotoUrlByPlace(String aliasName);

    void create(PlaceCreateRequestDTO placeCreateRequestDTO);

    void updateFilter(String aliasName, FilterRequestDTO filterRequestDTO);

    void updateCategory(String aliasName, Long categoryId);

}
