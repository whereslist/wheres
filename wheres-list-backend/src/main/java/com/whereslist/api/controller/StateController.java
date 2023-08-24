package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.StateDTO;
import com.whereslist.api.dto.mapper.StateMapper;
import com.whereslist.api.service.StateService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class StateController {
	private final StateService stateService;
	private final StateMapper stateMapper;

	public StateController(StateService stateService, StateMapper stateMapper) {
		this.stateService = stateService;
		this.stateMapper = stateMapper;
	}

	@GetMapping("/states")
	public @ResponseBody List<StateDTO> list() {
		return stateService.list().stream().map(stateMapper::toDTO).toList();
	}
	
	@GetMapping("/states/{stateId}")
	public ResponseEntity<StateDTO> findById(@PathVariable @NotNull @Positive Long stateId) {
		StateDTO state = stateService.findById(stateId).map(stateMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("State not found with ID: " + stateId));
		return ResponseEntity.ok(state);
	}

	@GetMapping("/states/lang/{languageCode}")
	public @ResponseBody List<StateDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return stateService.listByLanguage(languageCode).stream().map(stateMapper::toDTO).toList();
	}

	@GetMapping("/countries/{countryId}/states")
	public @ResponseBody List<StateDTO> listByCountry(@PathVariable @NotNull @Positive Long countryId) {
		return stateService.listByCountry(countryId).stream().map(stateMapper::toDTO).toList();
	}

	@GetMapping("/countries/{countryId}/states/{stateId}")
	public ResponseEntity<StateDTO> findByCountryAndId(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull @Positive Long stateId) {
		StateDTO state = stateService.findById(stateId).map(stateMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("State not found with ID: " + stateId));
		return ResponseEntity.ok(state);
	}

	@GetMapping("/countries/{countryId}/states/lang/{languageCode}")
	public @ResponseBody List<StateDTO> listByCountryAndLanguage(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return stateService.listByCountryAndLanguage(countryId, languageCode).stream().map(stateMapper::toDTO).toList();
	}

}
