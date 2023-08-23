package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Country;
import com.whereslist.api.repository.CountryRepository;

@Validated
@Service
public class CountryService {
	private final CountryRepository countryRepository;

	public CountryService(CountryRepository countryRepository) {
		this.countryRepository = countryRepository;
	}

	public Page<Country> listPageable(Pageable pageable) {
		return countryRepository.findAll(pageable);
	}

	public List<Country> list() {
		return countryRepository.findAll();
	}

	public List<Country> listByLanguage(String languageCode) {
		return countryRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public Optional<Country> findById(Long id) {
		return countryRepository.findById(id);
	}
}
