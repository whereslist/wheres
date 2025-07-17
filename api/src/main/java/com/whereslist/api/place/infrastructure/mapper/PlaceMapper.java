package com.whereslist.api.place.infrastructure.mapper;

import com.whereslist.api.address.domain.entity.Address;
import com.whereslist.api.address.infrastructure.mapper.AddressMapper;
import com.whereslist.api.alias.domain.entity.Alias;
import com.whereslist.api.alias.infrastructure.mapper.AliasMapper;
import com.whereslist.api.category.application.dto.CategoryResponseDTO;
import com.whereslist.api.category.domain.entity.Category;
import com.whereslist.api.category.infrastructure.mapper.CategoryMapper;
import com.whereslist.api.openingHour.domain.entity.ClosedDay;
import com.whereslist.api.openingHour.domain.entity.OpeningHour;
import com.whereslist.api.place.application.dto.PlaceCreateRequestDTO;
import com.whereslist.api.place.application.dto.PlaceResponseDTO;
import com.whereslist.api.place.domain.entity.Place;
import com.whereslist.api.place.infrastructure.persistence.PlaceEntity;
import com.whereslist.api.placeOwner.infrastructure.mapper.PlaceOwnerMapper;
import com.whereslist.api.search.domain.entity.PlaceDocument;
import com.whereslist.api.shared.domain.entity.PhoneNumber;
import com.whereslist.api.shared.infrastructure.mapper.PhoneNumberMapper;
import com.whereslist.api.shared.infrastructure.mapper.WeeklyOpeningHourMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlaceMapper {

    @Value("${file.upload.base-url}")
    private String baseUrl;

    public Place toDomain(PlaceEntity placeEntity) {
        if (placeEntity == null) {
            return null;
        }
        var place = new Place();
        if (placeEntity.getId() != null) {
            place.setId(placeEntity.getId());
        }
        if (placeEntity.getAliasEntity() != null) {
            place.setAlias(AliasMapper.toDomain(placeEntity.getAliasEntity()));
        }
        if (placeEntity.getName() != null) {
            place.setName(placeEntity.getName());
        }
        if (placeEntity.getDescription() != null) {
            place.setDescription(placeEntity.getDescription());
        }
        if (placeEntity.getPhotoUrl() != null) {
            place.setPhotoUrl(placeEntity.getPhotoUrl());
        }
        if (placeEntity.getPlaceOwnerEntity() != null) {
            place.setPlaceOwner(PlaceOwnerMapper.toDomain(placeEntity.getPlaceOwnerEntity()));
        }
        if (placeEntity.getAddressEntity() != null) {
            place.setAddress(AddressMapper.toDomain(placeEntity.getAddressEntity()));
        }
        if (placeEntity.getPhoneNumberEntity() != null) {
            place.setPhoneNumber(PhoneNumberMapper.toDomain(placeEntity.getPhoneNumberEntity()));
        }
        if (placeEntity.getCategoryEntity() != null) {
            place.setCategory(CategoryMapper.toDomain(placeEntity.getCategoryEntity()));
        }
        if (placeEntity.getWeeklyOpeningHoursEntity() != null) {
            place.setWeeklyOpeningHours(WeeklyOpeningHourMapper.toDomain(placeEntity.getWeeklyOpeningHoursEntity()));
        }
        if (placeEntity.getPlaceFilterEntity() != null) {
            place.setPlaceFilter(PlaceFilterMapper.toDomain(placeEntity.getPlaceFilterEntity()));
        }
        return place;
    }

    public PlaceEntity toEntity(Place place){
        if (place == null) {
            return null;
        }
        var placeEntity = new PlaceEntity();
        if (place.getId() != null) {
            placeEntity.setId(place.getId());
        }
        if (place.getAlias() != null) {
            placeEntity.setAliasEntity(AliasMapper.toEntity(place.getAlias()));
        }
        if (place.getName() != null) {
            placeEntity.setName(place.getName());
        }
        if (place.getDescription() != null) {
            placeEntity.setDescription(place.getDescription());
        }
        if (place.getPhotoUrl() != null) {
            placeEntity.setPhotoUrl(place.getPhotoUrl());
        }
        if (place.getPlaceOwner() != null) {
            placeEntity.setPlaceOwnerEntity(PlaceOwnerMapper.toEntity(place.getPlaceOwner()));
        }
        if (place.getAddress() != null) {
            placeEntity.setAddressEntity(AddressMapper.toEntity(place.getAddress()));
        }
        if (place.getPhoneNumber() != null) {
            placeEntity.setPhoneNumberEntity(PhoneNumberMapper.toEntity(place.getPhoneNumber()));
        }
        if (place.getCategory() != null) {
            placeEntity.setCategoryEntity(CategoryMapper.toEntity(place.getCategory()));
        }
        if (place.getWeeklyOpeningHours() != null) {
            placeEntity.setWeeklyOpeningHoursEntity(WeeklyOpeningHourMapper.toEntity(place.getWeeklyOpeningHours()));
        }
        if (place.getPlaceFilter() != null) {
            placeEntity.setPlaceFilterEntity(PlaceFilterMapper.toEntity(place.getPlaceFilter()));
        }

        return placeEntity;
    }

    public Place toDomain(PlaceCreateRequestDTO dto,
                          Alias alias,
                          Address address,
                          Category category,
                          List<OpeningHour> openingHours,
                          List<ClosedDay> closedDays) {
        if (dto == null) {
            return null;
        }
        if (!dto.agrees()) {
            return null;
        }
        var place = new Place();
        if (dto.placeAlias() != null) {
            place.setAlias(alias);
        }
        if (dto.name() != null) {
            place.setName(dto.name());
        }
        if (dto.address() != null) {
            place.setAddress(address);
        }
        if (dto.phoneNumber() != null) {
            var phoneNumber = new PhoneNumber(dto.countryCode(), dto.phoneNumber());
            place.setPhoneNumber(phoneNumber);
        }
        if (dto.categoryId() != null) {
            place.setCategory(category);
        }
        if (dto.openingHours() != null) {
            place.getWeeklyOpeningHours().setOpeningHours(openingHours);
        }
        if (dto.closedDays() != null) {
            place.getWeeklyOpeningHours().setClosedDays(closedDays);
        }
        place.getPlaceFilter().setCommercial(dto.isCommercial());
        place.getPlaceFilter().setMobile(dto.isMobile());
        place.getPlaceFilter().setNature(dto.isNature());
        place.getPlaceFilter().setResidence(dto.isResidence());
        place.getPlaceFilter().setPublicSpace(dto.isPublicSpace());
        return place;
    }

    public PlaceDocument toDocument(Place place) {
        if (place == null) {
            return null;
        }
        var placeDocument = new PlaceDocument();
        placeDocument.setId(place.getId());
        placeDocument.setAlias(place.getAlias().getAliasName());
        placeDocument.setName(place.getName());
        placeDocument.setDescription(place.getDescription());
        return placeDocument;
    }

    public PlaceResponseDTO toDTO(Place place) {
        if (place == null) {
            return null;
        }
        var fullUrl = place.getPhotoUrl() != null ? baseUrl + place.getPhotoUrl() : null;
        var category = new CategoryResponseDTO(
                place.getCategory().getId(),
                place.getCategory().getName()
        );

        return new PlaceResponseDTO(
                place.getName(),
                fullUrl,
                place.getAlias().getAliasName(),
                place.getDescription(),
                category,
                place.isOpen(),
                place.getPlaceFilter().isCommercial(),
                place.getPlaceFilter().isMobile(),
                place.getPlaceFilter().isNature(),
                place.getPlaceFilter().isResidence(),
                place.getPlaceFilter().isPublicSpace(),
                place.getWeeklyOpeningHours().groupByDay());
    }

}
