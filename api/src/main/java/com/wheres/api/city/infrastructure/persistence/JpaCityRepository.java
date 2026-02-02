package com.wheres.api.city.infrastructure.persistence;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.domain.repository.CityRepository;
import com.wheres.api.city.infrastructure.mapper.CityMapper;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.infrastructure.mapper.RegionMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaCityRepository implements CityRepository {
    private final SpringDataCityRepository springDataCityRepository;
    private final RegionMapper regionMapper;
    private final CityMapper cityMapper;

    public JpaCityRepository(SpringDataCityRepository springDataCityRepository,
                             RegionMapper regionMapper,
                             CityMapper cityMapper) {
        this.springDataCityRepository = springDataCityRepository;
        this.regionMapper = regionMapper;
        this.cityMapper = cityMapper;
    }

    @Override
    public Optional<City> findByNameIgnoreCaseAndRegion(String name, Region region) {
        var regionEntity = regionMapper.toEntity(region);
        return springDataCityRepository
                .findByNameIgnoreCaseAndRegionEntity(name, regionEntity)
                .map(cityMapper::toDomain);
    }

    @Override
    public Optional<City> findByNameIgnoreCase(String name) {
        return springDataCityRepository
                .findByNameIgnoreCase(name)
                .map(cityMapper::toDomain);
    }

    @Override
    public List<City> listByRegion(Region region) {
        var regionEntity = regionMapper.toEntity(region);
        return springDataCityRepository
                .findByRegionEntity(regionEntity)
                .stream()
                .map(cityMapper::toDomain)
                .toList();
    }

    @Override
    public List<City> listByRegionCode(String regionCode) {
        return springDataCityRepository
                .findByRegionEntity_RegionCode(regionCode)
                .stream()
                .map(cityMapper::toDomain)
                .toList();
    }

    @Override
    public City save(City city) {
        var cityEntity = cityMapper.toEntity(city);
        var savedEntity = springDataCityRepository.save(cityEntity);
        return cityMapper.toDomain(savedEntity);
    }

}