package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.Country;
import com.whereslist.api.service.CountryService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/countries")
public class CountryController {
	private final CountryService countryService;

	public CountryController(CountryService countryService) {
		this.countryService = countryService;
	}

	@GetMapping
	public @ResponseBody List<Country> list() {
		return countryService.list();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Country> findById(@PathVariable @NotNull @Positive Long id) {
		Country country = countryService.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Country not found with ID: " + id));
		return ResponseEntity.ok(country);
	}
}
