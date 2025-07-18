package com.wheres.api.city.application.usecase;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.domain.repository.CityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindCityByIdUseCase {
    private final CityRepository cityRepository;

    public FindCityByIdUseCase(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    public City execute(Long id) {
        return cityRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }
}
