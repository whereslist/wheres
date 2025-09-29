package com.wheres.api.city.infrastructure.persistence;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.domain.repository.CityRepository;
import com.wheres.api.city.infrastructure.mapper.CityMapper;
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
    public Optional<City> findByNameAndRegionCode(String name, String regionCode) {
        return springDataCityRepository
                .findByNameAndRegionCode(name, regionCode)
                .map(cityMapper::toDomain);
    }

    @Override
    public Optional<City> findByNameAndRegionCodeAndLanguageCode(String name, String regionCode, String languageCode) {
        return springDataCityRepository
                .findByNameAndRegionCodeAndLanguageCode(name, regionCode, languageCode)
                .map(cityMapper::toDomain);
    }

    @Override
    public List<City> listByRegionId(Long regionId) {
        return springDataCityRepository
                .findByRegionId(regionId)
                .stream()
                .map(cityMapper::toDomain)
                .toList();
    }

    @Override
    public List<City> listByRegionIdAndLanguageCode(Long regionId, String languageCode) {
        return springDataCityRepository
                .findByRegionIdAndLanguageCode(regionId, languageCode)
                .stream()
                .map(cityMapper::toDomain)
                .toList();
    }
}