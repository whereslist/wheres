package com.wheres.api.region.application.usecase;

import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.domain.repository.RegionRepository;
import com.wheres.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListRegionByCountryAndLanguageUseCase {

    private final RegionRepository regionRepository;

    public ListRegionByCountryAndLanguageUseCase(RegionRepository regionRepository) {
        this.regionRepository = regionRepository;
    }

    public List<Region> execute(String countryCode) {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        return regionRepository
                .listByCountryCodeAndLanguageCode(countryCode, languageCodeLocale);
    }
}
