package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.CountryDTO;
import com.whereslist.api.dto.mapper.CountryMapper;
import com.whereslist.api.model.Country;
import com.whereslist.api.service.CountryService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/countries")
public class CountryController {
	private final CountryService countryService;
	private final CountryMapper countryMapper;

	public CountryController(CountryService countryService, CountryMapper countryMapper) {
		this.countryService = countryService;
		this.countryMapper = countryMapper;
	}

	@GetMapping
	public @ResponseBody List<CountryDTO> list() {
		return countryService.list().stream().map(countryMapper::toDTO).toList();
	}

	@GetMapping("/{countryId}")
	public ResponseEntity<Country> findById(@PathVariable @NotNull @Positive Long countryId) {
		Country country = countryService.findById(countryId)
				.orElseThrow(() -> new EntityNotFoundException("Country not found with ID: " + countryId));
		return ResponseEntity.ok(country);
	}

	@GetMapping("/lang/{languageCode}")
	public @ResponseBody List<CountryDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return countryService.listByLanguage(languageCode).stream().map(countryMapper::toDTO).toList();
	}

}
