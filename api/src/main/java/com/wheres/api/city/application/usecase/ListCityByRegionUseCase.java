package com.wheres.api.city.application.usecase;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.domain.repository.CityRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListCityByRegionUseCase {
    private final CityRepository cityRepository;

    public ListCityByRegionUseCase(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    public List<City> execute(String regionCode) {
        return cityRepository.listByRegionCode(regionCode);
    }
}
