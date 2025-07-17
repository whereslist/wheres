package com.whereslist.api.city.application.usecase;

import com.whereslist.api.city.domain.entity.City;
import com.whereslist.api.city.domain.repository.CityRepository;
import com.whereslist.api.shared.exception.RecordNotFoundException;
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
