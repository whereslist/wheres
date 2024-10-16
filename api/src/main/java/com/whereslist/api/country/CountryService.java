package com.whereslist.api.country;

import com.whereslist.api.country.control.CountryRepository;
import com.whereslist.api.country.entity.Country;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class CountryService {
	private final CountryRepository countryRepository;

	public CountryService(CountryRepository countryRepository) {
		this.countryRepository = countryRepository;
	}

	public Page<Country> listPageable(@NonNull Pageable pageable) {
		return countryRepository.findAll(pageable);
	}

	public List<Country> list() {
		return countryRepository.findAll();
	}

	public List<Country> listByLanguage(String languageCode) {
		return countryRepository.findByLanguageCodeForTextTranslations(languageCode);
	}

	public Optional<Country> findById(@NonNull Long id) {
		return countryRepository.findById(id);
	}
}
