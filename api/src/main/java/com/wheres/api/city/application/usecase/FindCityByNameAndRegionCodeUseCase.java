package com.wheres.api.city.application.usecase;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.domain.repository.CityRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
public class FindCityByNameAndRegionCodeUseCase {
    private final CityRepository cityRepository;

    public FindCityByNameAndRegionCodeUseCase(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    public Optional<City> execute(String cityName, String regionCode) {
        return cityRepository.findByNameAndRegionCode(cityName, regionCode);
    }
}
