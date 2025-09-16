package com.wheres.api.region.application.usecase;

import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.domain.repository.RegionRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindRegionByRegionCodeAndCountryCodeUseCase {
    private final RegionRepository regionRepository;

    public FindRegionByRegionCodeAndCountryCodeUseCase(RegionRepository regionRepository) {
        this.regionRepository = regionRepository;
    }

    public Region execute(String regionCode, String countryCode) {
        return regionRepository.findByRegionCodeAndCountryCode(regionCode, countryCode).orElseThrow(()
                -> new RecordNotFoundException(regionCode));
    }

}