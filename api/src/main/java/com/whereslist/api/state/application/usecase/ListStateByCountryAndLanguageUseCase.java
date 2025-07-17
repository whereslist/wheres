package com.whereslist.api.state.application.usecase;

import com.whereslist.api.shared.util.LocaleUtil;
import com.whereslist.api.state.application.dto.StateResponseDTO;
import com.whereslist.api.state.domain.entity.State;
import com.whereslist.api.state.domain.repository.StateRepository;
import com.whereslist.api.state.infrastructure.mapper.StateMapper;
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

    public List<StateResponseDTO> executeAsDto(Long countryId) {
        return execute(countryId)
                .stream()
                .map(StateMapper::toDTO)
                .toList();
    }
}
