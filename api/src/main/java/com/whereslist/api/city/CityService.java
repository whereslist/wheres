package com.whereslist.api.city;

import com.whereslist.api.city.control.CityRepository;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.state.entity.State;
import com.whereslist.api.state.control.StateRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class CityService {
	private final CityRepository cityRepository;
	private final StateRepository stateRepository;

	public CityService(CityRepository cityRepository, StateRepository stateRepository) {
		this.cityRepository = cityRepository;
		this.stateRepository = stateRepository;
	}

	public Page<City> listPageable(@NonNull Pageable pageable) {
		return cityRepository.findAll(pageable);
	}

	public List<City> list() {
		return cityRepository.findAll();
	}

	public List<City> listByLanguage(String languageCode) {
		return cityRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public List<City> listByState(@NonNull Long stateId) {
		State state = stateRepository.findById(stateId).orElseThrow(() -> new RecordNotFoundException(stateId));
		return cityRepository.findByState(state);
	}

	public List<City> listByStateAndLanguage(@NonNull Long stateId, String languageCode) {
		State state = stateRepository.findById(stateId).orElseThrow(() -> new RecordNotFoundException(stateId));
		return cityRepository.findByStateAndTextTranslationsLanguageLanguageCode(state, languageCode);
	}

	public Optional<City> findById(@NonNull Long cityId) {
		return cityRepository.findById(cityId);
	}
}