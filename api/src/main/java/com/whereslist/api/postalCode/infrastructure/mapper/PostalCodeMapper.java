package com.whereslist.api.postalCode.infrastructure.mapper;

import com.whereslist.api.country.domain.entity.Country;
import com.whereslist.api.country.infrastructure.mapper.CountryMapper;
import com.whereslist.api.postalCode.application.dto.PostalCodeRequestDTO;
import com.whereslist.api.postalCode.domain.entity.PostalCode;
import com.whereslist.api.postalCode.infrastructure.persistence.PostalCodeEntity;
import org.springframework.stereotype.Component;

@Component
public class PostalCodeMapper {

    public static PostalCode toDomain(PostalCodeRequestDTO dto, Country country) {
        if (dto == null) {
            return null;
        }
        var postalCode = new PostalCode();
        if (dto.code() != null) {
            postalCode.setCode(dto.code());
        }
        if (dto.countryId() != null) {
            postalCode.setCountry(country);
        }
        return postalCode;
    }

    public static PostalCode toDomain(PostalCodeEntity entity) {
        if (entity == null) {
            return null;
        }
        var postalCode = new PostalCode();
        if (entity.getId() != null) {
            postalCode.setId(entity.getId());
        }
        if (entity.getCode() != null) {
            postalCode.setCode(entity.getCode());
        }
        if (entity.getCountryEntity() != null) {
            postalCode.setCountry(CountryMapper.toDomain(entity.getCountryEntity()));
        }
        return postalCode;
    }

    public static PostalCodeEntity toEntity(PostalCode postalCode, Country country) {
        if (postalCode == null) {
            return null;
        }
        var postalCodeEntity = new PostalCodeEntity();

        if (postalCode.getCode() != null) {
            postalCodeEntity.setCode(postalCode.getCode());
        }
        if (postalCode.getCountry() != null && country != null) {
            postalCodeEntity.setCountryEntity(CountryMapper.toEntity(country));
        }
        return postalCodeEntity;
    }
}
