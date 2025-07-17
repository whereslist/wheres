package com.whereslist.api.country.infrastructure.mapper;

import com.whereslist.api.country.application.dto.CountryResponseDTO;
import com.whereslist.api.country.domain.entity.Country;
import com.whereslist.api.country.infrastructure.persistence.CountryEntity;
import com.whereslist.api.translation.infrastructure.mapper.TextMapper;
import org.springframework.stereotype.Component;

@Component
public class CountryMapper {

    public static Country toDomain(CountryEntity entity) {
        if (entity == null) {
            return null;
        }

        var country = new Country();

        if (entity.getId() != null) {
            country.setId(entity.getId());
        }
        if (entity.getTextEntity() != null) {
            var text = TextMapper.toDomain(entity.getTextEntity());
            country.setText(text);
        }
        if (entity.getName() != null) {
            country.setName(entity.getName());
        }
        return country;
    }

    public static CountryEntity toEntity(Country country) {
        if (country == null) {
            return null;
        }

        var countryEntity = new CountryEntity();

        if (country.getId() != null) {
            countryEntity.setId(country.getId());
        }
        if (country.getText() != null) {
            var textEntity = TextMapper.toEntity(country.getText());
            countryEntity.setTextEntity(textEntity);
        }
        if (country.getName() != null) {
            countryEntity.setName(country.getName());
        }

        return countryEntity;
    }

    public static CountryResponseDTO toDTO(Country country) {
        if (country == null) {
            return null;
        }
        return new CountryResponseDTO(country.getId(), country.getName());
    }

}
