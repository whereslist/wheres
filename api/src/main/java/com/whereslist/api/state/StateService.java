package com.whereslist.api.state;

import com.whereslist.api.country.entity.Country;
import com.whereslist.api.country.control.CountryRepository;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.state.control.StateRepository;
import com.whereslist.api.state.entity.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class StateService {
	private final StateRepository stateRepository;
	private final CountryRepository countryRepository;

	public StateService(StateRepository stateRepository, CountryRepository countryRepository) {
		this.stateRepository = stateRepository;
		this.countryRepository = countryRepository;
	}

	public Page<State> listPageable(@NonNull Pageable pageable) {
		return stateRepository.findAll(pageable);
	}

	public List<State> list() {
		return stateRepository.findAll();
	}
	
	public List<State> listByLanguage(String languageCode) {
		return stateRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public List<State> listByCountry(@NonNull Long countryId) {
		Country country = countryRepository.findById(countryId)
				.orElseThrow(() -> new RecordNotFoundException(countryId));
		return stateRepository.findByCountry(country);
	}

	public List<State> listByCountryAndLanguage(@NonNull Long countryId, String languageCode) {
		Country country = countryRepository.findById(countryId)
				.orElseThrow(() -> new RecordNotFoundException(countryId));
		return stateRepository.findByCountryAndTextTranslationsLanguageLanguageCode(country, languageCode);
	}

	public Optional<State> findById(@NonNull Long id) {
		return stateRepository.findById(id);
	}
}
