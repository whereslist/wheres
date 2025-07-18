package com.wheres.api.district.application.usecase;

import com.wheres.api.district.application.dto.DistrictResponseDTO;
import com.wheres.api.district.domain.entity.District;
import com.wheres.api.district.domain.repository.DistrictRepository;
import com.wheres.api.district.infrastructure.mapper.DistrictMapper;
import com.wheres.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListDistrictByCityAndLanguageUseCase {
    private final DistrictRepository districtRepository;

    public ListDistrictByCityAndLanguageUseCase(DistrictRepository districtRepository) {
        this.districtRepository = districtRepository;
    }

    public List<District> execute(Long cityId) {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return districtRepository.listByCity(cityId);
        }
        return districtRepository.listByCityIdAndLanguageCode(cityId, languageCodeLocale);
    }

    public List<DistrictResponseDTO> executeAsDto(Long cityId) {
        return this.execute(cityId)
                .stream()
                .map(DistrictMapper::toDTO)
                .toList();
    }
}
