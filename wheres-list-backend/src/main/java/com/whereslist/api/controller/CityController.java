package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.CityDTO;
import com.whereslist.api.dto.mapper.CityMapper;
import com.whereslist.api.service.CityService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class CityController {
	private final CityService cityService;
	private final CityMapper cityMapper;

	public CityController(CityService cityService, CityMapper cityMapper) {
		this.cityService = cityService;
		this.cityMapper = cityMapper;
	}

	@GetMapping("/cities")
	public @ResponseBody List<CityDTO> list() {
		return cityService.list().stream().map(cityMapper::toDTO).toList();
	}

	@GetMapping("/cities/{citieId}")
	public ResponseEntity<CityDTO> findById(@PathVariable @NotNull @Positive Long citieId) {
		CityDTO city = cityService.findById(citieId).map(cityMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("City not found with ID: " + citieId));
		return ResponseEntity.ok(city);
	}

	@GetMapping("/cities/lang/{languageCode}")
	public @ResponseBody List<CityDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return cityService.listByLanguage(languageCode).stream().map(cityMapper::toDTO).toList();
	}

	@GetMapping("/countries/{countryId}/states/{stateId}/cities")
	public @ResponseBody List<CityDTO> listByState(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull @Positive Long stateId) {
		return cityService.listByState(stateId).stream().map(cityMapper::toDTO).toList();
	}

	@GetMapping("/countries/{countryId}/states/{stateId}/cities/{citieId}")
	public ResponseEntity<CityDTO> findByStateAndId(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull @Positive Long stateId, @PathVariable @NotNull @Positive Long citieId) {
		CityDTO city = cityService.findById(citieId).map(cityMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("City not found with ID: " + citieId));
		return ResponseEntity.ok(city);
	}

	@GetMapping("/countries/{countryId}/states/{stateId}/cities/lang/{languageCode}")
	public @ResponseBody List<CityDTO> listByStateAndLanguage(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull @Positive Long stateId, @PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return cityService.listByStateAndLanguage(stateId, languageCode).stream().map(cityMapper::toDTO).toList();
	}


}
