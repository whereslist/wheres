package com.wheres.api.place.domain.repository;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.openingHour.domain.entity.ClosedDay;
import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.place.application.dto.FilterRequestDTO;
import com.wheres.api.place.application.dto.PlaceCreateRequestDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.shared.domain.repository.BaseProfileRepository;

import java.util.List;

public interface PlaceRepository extends BaseProfileRepository<Place> {

    boolean isOpen(String aliasName);

    Place getPlaceByAliasName(String aliasName);

    List<Place> getPlacesByPlaceOwner();

    List<OpeningHour> getOpeningHoursByPlace(String aliasName);

    List<ClosedDay> getClosedDaysByPlace(String aliasName);

    Address getAddressByPlace(String aliasName);

    Category getCategoryByPlace(String aliasName);

    String getPhotoUrlByPlace(String aliasName);

    void save(PlaceCreateRequestDTO placeCreateRequestDTO);

    void updateFilter(String aliasName, FilterRequestDTO filterRequestDTO);

    void updateCategory(String aliasName, Category category);

    boolean delete(String aliasName);
}
