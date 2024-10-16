package com.whereslist.api.district.control;

import com.whereslist.api.district.boundary.DistrictResponseDTO;
import com.whereslist.api.district.entity.District;
import org.springframework.stereotype.Component;

@Component
public class DistrictResponseMapper {

    public DistrictResponseDTO toDTO(District district) {

        if (district == null) {
            return null;
        }

        return new DistrictResponseDTO(district.getId(), district.getName());
    }

}
