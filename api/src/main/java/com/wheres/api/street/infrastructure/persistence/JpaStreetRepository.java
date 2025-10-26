package com.wheres.api.street.infrastructure.persistence;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.infrastructure.mapper.CityMapper;
import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.domain.repository.StreetRepository;
import com.wheres.api.street.infrastructure.mapper.StreetMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaStreetRepository implements StreetRepository {
    private final SpringDataStreetRepository springDataStreetRepository;
    private final CityMapper cityMapper;
    private final StreetMapper streetMapper;

    public JpaStreetRepository(SpringDataStreetRepository springDataStreetRepository,
                               CityMapper cityMapper,
                               StreetMapper streetMapper) {
        this.springDataStreetRepository = springDataStreetRepository;
        this.cityMapper = cityMapper;
        this.streetMapper = streetMapper;
    }

    @Override
    public Optional<Street> findByNameIgnoreCaseAndCity(String name, City city) {
        var cityEntity = cityMapper.toEntity(city);
        return springDataStreetRepository
                .findByNameIgnoreCaseAndCityEntity(name, cityEntity)
                .map(streetMapper::toDomain);
    }

    @Override
    public Street save(Street street) {
        var streetEntity = streetMapper.toEntity(street);
        var savedEntity = springDataStreetRepository.save(streetEntity);
        return streetMapper.toDomain(savedEntity);
    }

}
