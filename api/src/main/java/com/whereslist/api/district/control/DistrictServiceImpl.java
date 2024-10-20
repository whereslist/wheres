package com.whereslist.api.district.control;

import com.whereslist.api.city.control.CityRepository;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.district.boundary.DistrictService;
import com.whereslist.api.district.entity.District;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class DistrictServiceImpl implements DistrictService {

    private final DistrictRepository districtRepository;
    private final CityRepository cityRepository;

    public DistrictServiceImpl(DistrictRepository districtRepository, CityRepository cityRepository) {
        this.districtRepository = districtRepository;
        this.cityRepository = cityRepository;
    }

    @Override
    public List<District> listByCity(Long cityId) {
        City city = cityRepository.findById(cityId).orElseThrow(() -> new RecordNotFoundException(cityId));
        return districtRepository.findByCity(city);
    }

}
