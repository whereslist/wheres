package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Country;
import com.whereslist.api.model.State;
import com.whereslist.api.repository.CountryRepository;
import com.whereslist.api.repository.StateRepository;

import jakarta.persistence.EntityNotFoundException;

@Validated
@Service
public class StateService {
	private final StateRepository stateRepository;
	private final CountryRepository countryRepository;

	public StateService(StateRepository stateRepository, CountryRepository countryRepository) {
		this.stateRepository = stateRepository;
		this.countryRepository = countryRepository;
	}

	public Page<State> listPageable(Pageable pageable) {
		return stateRepository.findAll(pageable);
	}

	public List<State> list() {
		return stateRepository.findAll();
	}

	public List<State> listForCountry(Long countryId) {
		Country country = countryRepository.findById(countryId)
				.orElseThrow(() -> new EntityNotFoundException("Country not found with ID: " + countryId));
		return stateRepository.findByCountry(country);
	}

	public Optional<State> findById(Long id) {
		return stateRepository.findById(id);
	}
}
