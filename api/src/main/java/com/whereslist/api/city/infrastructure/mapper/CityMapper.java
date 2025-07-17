package com.whereslist.api.city.infrastructure.mapper;

import com.whereslist.api.city.domain.entity.City;
import com.whereslist.api.city.infrastructure.persistence.CityEntity;
import com.whereslist.api.state.infrastructure.mapper.StateMapper;
import com.whereslist.api.translation.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {StateMapper.class, TextMapper.class}
)
public interface CityMapper {

    @Mapping(source = "stateEntity", target = "state")
    @Mapping(source = "textEntity", target = "text")
    City toDomain(CityEntity entity);

    @Mapping(source = "state", target = "stateEntity")
    @Mapping(source = "text", target = "textEntity")
    CityEntity toEntity(City city);
}
