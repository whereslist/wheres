package com.wheres.api.place.infrastructure.mapper;

import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.category.infrastructure.mapper.CategoryMapper;
import com.wheres.api.openingHour.infrastructure.mapper.WeeklyOpeningHourMapper;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.infrastructure.persistence.PlaceEntity;
import com.wheres.api.placeOwner.infrastructure.mapper.PlaceOwnerMapper;
import com.wheres.api.review.infrastructure.mapper.ReviewSummaryMapper;
import com.wheres.api.shared.feature.infrastructure.mapper.PhoneNumberMapper;
import com.wheres.api.shared.feature.infrastructure.mapper.ProfileMapper;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                ProfileMapper.class,
                AliasMapper.class,
                PlaceOwnerMapper.class,
                AddressMapper.class,
                PhoneNumberMapper.class,
                CategoryMapper.class,
                WeeklyOpeningHourMapper.class,
                PlaceFilterMapper.class,
                ReviewSummaryMapper.class
        }
)
public interface PlaceMapper {

    @Mapping(source = "aliasEntity", target = "alias")
    @Mapping(source = "placeOwnerEntity", target = "placeOwner")
    @Mapping(source = "addressEntity", target = "address")
    @Mapping(source = "categoryEntity", target = "category")
    @Mapping(source = "reviewSummary", target = "reviewSummary")
    @Mapping(source = "parentPlaceEntity", target = "parentPlace")
    Place toDomain(PlaceEntity entity);

    @InheritInverseConfiguration
    @Mapping(source = "parentPlace", target = "parentPlaceEntity")
    @Mapping(source = "reviewSummary", target = "reviewSummary")
    PlaceEntity toEntity(Place place);

}
