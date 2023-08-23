package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.DivisionDTO;
import com.whereslist.api.dto.mapper.DivisionMapper;
import com.whereslist.api.service.DivisionService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/divisions")
public class DivisionController {
	private final DivisionService divisionService;
	private final DivisionMapper divisionMapper;

	public DivisionController(DivisionService divisionService,DivisionMapper divisionMapper) {
		this.divisionService = divisionService;
		this.divisionMapper = divisionMapper;
	}

	@GetMapping
	public @ResponseBody List<DivisionDTO> list() {
		return divisionService.list().stream().map(divisionMapper::toDTO).toList();
	}

	@GetMapping("/lang/{languageCode}")
	public @ResponseBody List<DivisionDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return divisionService.listByLanguage(languageCode).stream().map(divisionMapper::toDTO).toList();
	}

	@GetMapping("/{id}")
	public ResponseEntity<DivisionDTO> findById(@PathVariable @NotNull @Positive Long id) {
		DivisionDTO divisionDTO = divisionService.findById(id).map(divisionMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Division not found with ID: " + id));
		return ResponseEntity.ok(divisionDTO);
	}
}
