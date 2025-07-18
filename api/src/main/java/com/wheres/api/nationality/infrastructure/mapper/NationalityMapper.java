package com.wheres.api.nationality.infrastructure.mapper;

import com.wheres.api.country.infrastructure.mapper.CountryMapper;
import com.wheres.api.nationality.application.dto.NationalityResponseDTO;
import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.nationality.infrastructure.persistence.NationalityEntity;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.springframework.stereotype.Component;

@Component
public class NationalityMapper {

    public static Nationality toDomain(NationalityEntity entity) {
        if (entity == null) {
            return null;
        }

        var nationality = new Nationality();

        if (entity.getId() != null) {
            nationality.setId(entity.getId());
        }
        if (entity.getTextEntity() != null) {
            var text = TextMapper.toDomain(entity.getTextEntity());
            nationality.setText(text);
        }
        if (entity.getName() != null) {
            nationality.setName(entity.getName());
        }
        if (entity.getCountryEntity() != null) {
            nationality.setCountry(CountryMapper.toDomain(entity.getCountryEntity()));
        }
        return nationality;
    }

    public static NationalityResponseDTO toDTO(Nationality nationality) {
        if (nationality == null) {
            return null;
        }
        return new NationalityResponseDTO(nationality.getId(), nationality.getName());
    }

}