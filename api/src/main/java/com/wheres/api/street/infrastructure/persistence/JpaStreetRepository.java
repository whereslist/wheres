package com.wheres.api.street.infrastructure.persistence;

import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.domain.repository.StreetRepository;
import com.wheres.api.street.infrastructure.mapper.StreetMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaStreetRepository implements StreetRepository {
    private final SpringDataStreetRepository springDataStreetRepository;
    private final StreetMapper streetMapper;

    public JpaStreetRepository(SpringDataStreetRepository springDataStreetRepository,
                               StreetMapper streetMapper) {
        this.springDataStreetRepository = springDataStreetRepository;
        this.streetMapper = streetMapper;
    }

    @Override
    public Optional<Street> findById(Long streetId) {
        return springDataStreetRepository
                .findById(streetId)
                .map(streetMapper::toDomain);
    }

    @Override
    public List<Street> listByLocalityId(Long localityId) {
        return springDataStreetRepository
                .findByLocalityId(localityId)
                .stream()
                .map(streetMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Street> findByCodeAndCountryId(String code, UUID countryId) {
        return springDataStreetRepository
                .findByCodeAndCountryId(code, countryId)
                .map(streetMapper::toDomain);
    }

    @Override
    public Street findOrSave(Street street) {
        return streetMapper.toDomain(
                springDataStreetRepository
                        .save(streetMapper.toEntity(street)));
    }
}
