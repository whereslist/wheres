package com.whereslist.api.city;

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
@RequestMapping("/api/public")
public class CityController {
	private final CityService cityService;
	private final CityResponseMapper cityMapper;

	public CityController(CityService cityService, CityResponseMapper cityMapper) {
		this.cityService = cityService;
		this.cityMapper = cityMapper;
	}

	@GetMapping("/cities/{cityId}")
	public ResponseEntity<CityResponseDTO> findById(@PathVariable @NotNull @Positive @NonNull Long cityId) {
		CityResponseDTO city = cityService.findById(cityId).map(cityMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException(cityId));
		return ResponseEntity.ok(city);
	}

	@GetMapping("/cities/by-state/{stateId}")
	public @ResponseBody List<CityResponseDTO> listByState(@PathVariable @NotNull @Positive @NonNull Long stateId) {
		return cityService.listByState(stateId).stream().map(cityMapper::toDTO).toList();
	}

	@GetMapping("/cities/by-state/{stateId}/lang/{languageCode}")
	public @ResponseBody List<CityResponseDTO> listByStateAndLanguage(@PathVariable @NotNull @Positive @NonNull Long stateId,
			@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return cityService.listByStateAndLanguage(stateId, languageCode).stream().map(cityMapper::toDTO).toList();
	}

	@GetMapping("/cities/{cityId}/states/{stateId}") // ?
	public ResponseEntity<CityResponseDTO> findByCityIdAndState(@PathVariable @NotNull @Positive @NonNull Long cityId,
			@PathVariable @NotNull @Positive Long stateId) {
		CityResponseDTO city = cityService.findById(cityId).map(cityMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException(cityId));
		return ResponseEntity.ok(city);
	}

}
