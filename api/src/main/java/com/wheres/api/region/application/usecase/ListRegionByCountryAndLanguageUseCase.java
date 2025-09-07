package com.wheres.api.region.application.usecase;

import com.wheres.api.shared.util.LocaleUtil;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.domain.repository.RegionRepository;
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

    public List<Region> execute(Long countryId) {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return regionRepository.listByCountryId(countryId);
        }
        return regionRepository
                .listByCountryIdAndLanguageCode(countryId, languageCodeLocale);
    }
}
