package com.whereslist.api.nationality.application.usecase;

import com.whereslist.api.nationality.application.dto.NationalityResponseDTO;
import com.whereslist.api.nationality.domain.entity.Nationality;
import com.whereslist.api.nationality.domain.repository.NationalityRepository;
import com.whereslist.api.nationality.infrastructure.mapper.NationalityMapper;
import com.whereslist.api.shared.util.LocaleUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListNationalityByLanguageUseCase {
    private final NationalityRepository nationalityRepository;

    public ListNationalityByLanguageUseCase(NationalityRepository nationalityRepository) {
        this.nationalityRepository = nationalityRepository;
    }

    public List<Nationality> execute() {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return nationalityRepository.list();
        }
        return nationalityRepository.listByLanguageCode(languageCodeLocale);
    }

    public List<NationalityResponseDTO> executeAsDTO() {
        return execute()
                .stream()
                .map(NationalityMapper::toDTO)
                .toList();
    }
}
