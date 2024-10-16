package com.whereslist.api.district;

import com.whereslist.api.city.entity.City;
import com.whereslist.api.city.control.CityRepository;
import com.whereslist.api.district.control.DistrictRepository;
import com.whereslist.api.district.entity.District;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class DistrictService {
    private final DistrictRepository districtRepository;
    private final CityRepository cityRepository;

    public DistrictService(DistrictRepository districtRepository, CityRepository cityRepository) {
        this.districtRepository = districtRepository;
        this.cityRepository = cityRepository;
    }

    public List<District> listByCity(@NonNull Long cityId) {
        City city = cityRepository.findById(cityId).orElseThrow(() -> new RecordNotFoundException(cityId));
        return districtRepository.findByCity(city);
    }

}
