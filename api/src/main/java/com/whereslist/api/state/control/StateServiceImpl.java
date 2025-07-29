package com.whereslist.api.state.control;

import com.whereslist.api.country.control.CountryRepository;
import com.whereslist.api.country.entity.Country;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.state.boundary.StateService;
import com.whereslist.api.state.entity.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class StateServiceImpl implements StateService {

    private final StateRepository stateRepository;
    private final CountryRepository countryRepository;

    public StateServiceImpl(StateRepository stateRepository, CountryRepository countryRepository) {
        this.stateRepository = stateRepository;
        this.countryRepository = countryRepository;
    }

    @Override
    public Page<State> listPageable(Pageable pageable) {
        return stateRepository.findAll(pageable);
    }

    @Override
    public List<State> list() {
        return stateRepository.findAll();
    }

    @Override
    public List<State> listByLanguage(String languageCode) {
        return stateRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
    }

    @Override
    public List<State> listByCountry(Long countryId) {
        Country country = countryRepository.findById(countryId)
                .orElseThrow(() -> new RecordNotFoundException(countryId));
        return stateRepository.findByCountry(country);
    }

    @Override
    public List<State> listByCountryAndLanguage(Long countryId, String languageCode) {
        Country country = countryRepository.findById(countryId)
                .orElseThrow(() -> new RecordNotFoundException(countryId));
        return stateRepository.findByCountryAndTextTranslationsLanguageLanguageCode(country, languageCode);
    }

    @Override
    public Optional<State> findById(Long id) {
        return stateRepository.findById(id);
    }
}
