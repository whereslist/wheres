package com.whereslist.api.city.control;

import com.whereslist.api.city.boundary.CityService;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.state.control.StateRepository;
import com.whereslist.api.state.entity.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;
    private final StateRepository stateRepository;

    public CityServiceImpl(CityRepository cityRepository, StateRepository stateRepository) {
        this.cityRepository = cityRepository;
        this.stateRepository = stateRepository;
    }

    @Override
    public Page<City> listPageable(Pageable pageable) {
        return cityRepository.findAll(pageable);
    }

    @Override
    public List<City> list() {
        return cityRepository.findAll();
    }

    @Override
    public List<City> listByLanguage(String languageCode) {
        return cityRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
    }

    @Override
    public List<City> listByState(Long stateId) {
        State state = stateRepository.findById(stateId).orElseThrow(() -> new RecordNotFoundException(stateId));
        return cityRepository.findByState(state);
    }

    @Override
    public List<City> listByStateAndLanguage(Long stateId, String languageCode) {
        State state = stateRepository.findById(stateId).orElseThrow(() -> new RecordNotFoundException(stateId));
        return cityRepository.findByStateAndTextTranslationsLanguageLanguageCode(state, languageCode);
    }

    @Override
    public Optional<City> findById(Long cityId) {
        return cityRepository.findById(cityId);
    }
}