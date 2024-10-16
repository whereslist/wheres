package com.whereslist.api.country.boundary;

import com.whereslist.api.country.entity.Country;
import com.whereslist.api.country.CountryService;
import com.whereslist.api.country.control.CountryResponseMapper;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
