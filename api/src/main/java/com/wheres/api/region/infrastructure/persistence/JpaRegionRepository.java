package com.wheres.api.region.infrastructure.persistence;

import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.domain.repository.RegionRepository;
import com.wheres.api.region.infrastructure.mapper.RegionMapper;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class JpaRegionRepository implements RegionRepository {
    private final SpringDataRegionRepository springDataRegionRepository;
    private final RegionMapper regionMapper;

    public JpaRegionRepository(SpringDataRegionRepository springDataRegionRepository, RegionMapper regionMapper) {
        this.springDataRegionRepository = springDataRegionRepository;
        this.regionMapper = regionMapper;
    }

    @Override
    public Optional<Region> findById(Long id) {
        return springDataRegionRepository
                .findById(id)
                .map(regionMapper::toDomain);
    }

    @Override
    public Optional<Region> findByRegionCodeAndCountryCode(String regionCode, String countryCode) {
        return springDataRegionRepository
                .findByRegionCodeAndCountry_CountryCodeAlpha2(regionCode, countryCode)
                .map(regionMapper::toDomain);
    }

    @Override
    public List<Region> listByCountryIdAndLanguageCode(Long countryId, String languageCode) {
        var regionEntities = springDataRegionRepository.findAllByCountryId(countryId);

        if (regionEntities.isEmpty()) {
            return Collections.emptyList();
        }

        var textEntities = regionEntities.stream()
                .map(RegionEntity::getTextEntity)
                .filter(Objects::nonNull)
                .toList();

        if (!textEntities.isEmpty()) {
            springDataRegionRepository.loadTranslationsForTextEntities(textEntities, languageCode);
        }

        return regionEntities.stream()
                .map(regionMapper::toDomain)
                .toList();
    }
}
