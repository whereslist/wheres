package com.whereslist.api.city.infrastructure.persistence;

import com.whereslist.api.city.domain.entity.City;
import com.whereslist.api.city.domain.repository.CityRepository;
import com.whereslist.api.city.infrastructure.mapper.CityMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
public class JpaCityRepository implements CityRepository {
    private final SpringDataCityRepository springDataCityRepository;
    private final CityMapper cityMapper;

    public JpaCityRepository(SpringDataCityRepository springDataCityRepository,
                             CityMapper cityMapper) {
        this.springDataCityRepository = springDataCityRepository;
        this.cityMapper = cityMapper;
    }

    @Override
    public Optional<City> findById(Long cityId) {
        return springDataCityRepository
                .findById(cityId)
                .map(cityMapper::toDomain);
    }

    @Override
    public List<City> listByStateId(Long stateId) {
        return springDataCityRepository
                .findByStateId(stateId)
                .stream()
                .map(cityMapper::toDomain)
                .toList();
    }

    @Override
    public List<City> listByStateIdAndLanguageCode(Long stateId, String languageCode) {
        return springDataCityRepository
                .findByStateIdAndLanguageCode(stateId, languageCode)
                .stream()
                .map(cityMapper::toDomain)
                .toList();
    }
}