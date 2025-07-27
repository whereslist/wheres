package com.wheres.api.state.infrastructure.mapper;

import com.wheres.api.country.infrastructure.mapper.CountryMapper;
import com.wheres.api.state.domain.entity.State;
import com.wheres.api.state.infrastructure.persistence.StateEntity;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {CountryMapper.class, TextMapper.class}
)
public interface StateMapper {

    @Mapping(source = "countryEntity", target = "country")
    @Mapping(source = "textEntity", target = "text")
    State toDomain(StateEntity entity);

    @Mapping(source = "country", target = "countryEntity")
    @Mapping(source = "text", target = "textEntity")
    StateEntity toEntity(State domain);
}
