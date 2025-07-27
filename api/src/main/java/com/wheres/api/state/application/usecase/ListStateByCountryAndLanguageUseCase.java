package com.wheres.api.state.application.usecase;

import com.wheres.api.shared.util.LocaleUtil;
import com.wheres.api.state.domain.entity.State;
import com.wheres.api.state.domain.repository.StateRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListStateByCountryAndLanguageUseCase {

    private final StateRepository stateRepository;

    public ListStateByCountryAndLanguageUseCase(StateRepository stateRepository) {
        this.stateRepository = stateRepository;
    }

    public List<State> execute(Long countryId) {
        var languageCodeLocale = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (languageCodeLocale.equals(defaultLocale)) {
            return stateRepository.listByCountryId(countryId);
        }
        return stateRepository
                .listByCountryIdAndLanguageCode(countryId, languageCodeLocale);
    }
}
