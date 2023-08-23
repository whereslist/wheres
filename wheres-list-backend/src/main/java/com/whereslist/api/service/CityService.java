package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.City;
import com.whereslist.api.model.State;
import com.whereslist.api.repository.CityRepository;
import com.whereslist.api.repository.StateRepository;

import jakarta.persistence.EntityNotFoundException;

@Validated
@Service
public class CityService {
	private final CityRepository cityRepository;
	private final StateRepository stateRepository;

	public CityService(CityRepository cityRepository, StateRepository stateRepository) {
		this.cityRepository = cityRepository;
		this.stateRepository = stateRepository;
	}

	public Page<City> listPageable(Pageable pageable) {
		return cityRepository.findAll(pageable);
	}

	public List<City> list() {
		return cityRepository.findAll();
	}

	public List<City> listByLanguage(String languageCode) {
		return cityRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public List<City> listByState(Long stateId) {
		State state = stateRepository.findById(stateId)
				.orElseThrow(() -> new EntityNotFoundException("State not found with ID: " + stateId));
		return cityRepository.findByState(state);
	}

	public List<City> listByStateAndLanguage(Long stateId, String languageCode) {
		State state = stateRepository.findById(stateId)
				.orElseThrow(() -> new EntityNotFoundException("State not found with ID: " + stateId));
		return cityRepository.findByStateAndTextTranslationsLanguageLanguageCode(state, languageCode);
	}

	public Optional<City> findById(Long id) {
		return cityRepository.findById(id);
	}
}