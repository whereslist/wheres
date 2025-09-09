package com.wheres.api.locality.application.usecase;

import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.locality.domain.repository.LocalityRepository;
import com.wheres.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListLocalityByCityAndLanguageUseCase {
    private final LocalityRepository localityRepository;

    public ListLocalityByCityAndLanguageUseCase(LocalityRepository localityRepository) {
        this.localityRepository = localityRepository;
    }

    public List<Locality> execute(Long cityId) {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return localityRepository.listByCity(cityId);
        }
        return localityRepository.listByCityIdAndLanguageCode(cityId, languageCodeLocale);
    }

}
