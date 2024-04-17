package com.whereslist.api.country;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.shared.exception.RecordNotFoundException;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/public/countries")
public class CountryController {
	private final CountryService countryService;
	private final CountryResponseMapper countryMapper;

	public CountryController(CountryService countryService, CountryResponseMapper countryMapper) {
		this.countryService = countryService;
		this.countryMapper = countryMapper;
	}

	@GetMapping
	public @ResponseBody List<CountryResponseDTO> list() {
		return countryService.list().stream().map(countryMapper::toDTO).toList();
	}

	@GetMapping("/{countryId}")
	public ResponseEntity<Country> findById(@PathVariable @NotNull @Positive @NonNull Long countryId) {
		Country country = countryService.findById(countryId)
				.orElseThrow(() -> new RecordNotFoundException(countryId));
		return ResponseEntity.ok(country);
	}

	@GetMapping("/lang/{languageCode}")
	public @ResponseBody List<CountryResponseDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return countryService.listByLanguage(languageCode).stream().map(countryMapper::toDTO).toList();
	}

}
