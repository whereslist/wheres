package com.whereslist.api.district.infrastructure.mapper;

import com.whereslist.api.city.infrastructure.mapper.CityMapper;
import com.whereslist.api.district.application.dto.DistrictResponseDTO;
import com.whereslist.api.district.domain.entity.District;
import com.whereslist.api.district.infrastructure.persistence.DistrictEntity;
import com.whereslist.api.translation.infrastructure.mapper.TextMapper;
import org.springframework.stereotype.Component;

@Component
public class DistrictMapper {

    public static District toDomain(DistrictEntity entity) {

        if (entity == null) {
            return null;
        }

        var district = new District();

        if (entity.getId() != null) {
            district.setId(entity.getId());
        }
        if (entity.getTextEntity() != null) {
            var text = TextMapper.toDomain(entity.getTextEntity());
            district.setText(text);
        }
        if (entity.getName() != null) {
            district.setName(entity.getName());
        }
        if (entity.getCityEntity() != null) {
            var city = CityMapper.toDomain(entity.getCityEntity());
            district.setCity(city);
        }

        return district;
    }

    public static DistrictResponseDTO toDTO(District district) {

        if (district == null) {
            return null;
        }

        return new DistrictResponseDTO(district.getId(), district.getName());
    }

}
