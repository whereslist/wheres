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
@RequestMapping("/api")
public class DivisionController {
	private final DivisionService divisionService;
	private final DivisionMapper divisionMapper;

	public DivisionController(DivisionService divisionService,DivisionMapper divisionMapper) {
		this.divisionService = divisionService;
		this.divisionMapper = divisionMapper;
	}

	@GetMapping("/divisions")
	public @ResponseBody List<DivisionDTO> list() {
		return divisionService.list().stream().map(divisionMapper::toDTO).toList();
	}
	
	@GetMapping("/divisions/{divisionId}")
	public ResponseEntity<DivisionDTO> findById(@PathVariable @NotNull @Positive Long divisionId) {
		DivisionDTO divisionDTO = divisionService.findById(divisionId).map(divisionMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Division not found with ID: " + divisionId));
		return ResponseEntity.ok(divisionDTO);
	}

	@GetMapping("/divisions/lang/{languageCode}")
	public @ResponseBody List<DivisionDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return divisionService.listByLanguage(languageCode).stream().map(divisionMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions")
	public @ResponseBody List<DivisionDTO> listBySection(@PathVariable @NotNull @Positive Long sectionId) {
		return divisionService.listBySection(sectionId).stream().map(divisionMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/lang/{languageCode}")
	public @ResponseBody List<DivisionDTO> listBySectionAndLanguage(@PathVariable @NotNull @Positive Long sectionId, @PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		return divisionService.listBySectionAndLanguage(sectionId, languageCode).stream().map(divisionMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}")
	public ResponseEntity<DivisionDTO> findBySectionAndId(@PathVariable @NotNull @Positive Long sectionId, @PathVariable @NotNull @Positive Long divisionId) {
		DivisionDTO divisionDTO = divisionService.findById(divisionId).map(divisionMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Division not found with ID: " + divisionId));
		return ResponseEntity.ok(divisionDTO);
	}
}
