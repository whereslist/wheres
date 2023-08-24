package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.GrupoDTO;
import com.whereslist.api.dto.mapper.GrupoMapper;
import com.whereslist.api.service.GrupoService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class GrupoController {
	private final GrupoService grupoService;
	private final GrupoMapper grupoMapper;

	public GrupoController(GrupoService grupoService, GrupoMapper grupoMapper) {
		this.grupoService = grupoService;
		this.grupoMapper = grupoMapper;
	}

	@GetMapping("/groups")
	public @ResponseBody List<GrupoDTO> list() {
		return grupoService.list().stream().map(grupoMapper::toDTO).toList();
	}

	@GetMapping("/groups/{groupId}")
	public ResponseEntity<GrupoDTO> findById(@PathVariable @NotNull @Positive Long groupId) {
		GrupoDTO grupoDTO = grupoService.findById(groupId).map(grupoMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Group not found with ID: " + groupId));
		return ResponseEntity.ok(grupoDTO);
	}

	@GetMapping("/groups/lang/{languageCode}")
	public @ResponseBody List<GrupoDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return grupoService.listByLanguage(languageCode).stream().map(grupoMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}/groups")
	public @ResponseBody List<GrupoDTO> listByDivision(@PathVariable @NotNull @Positive Long sectionId,
			@PathVariable @NotNull @Positive Long divisionId) {
		return grupoService.listByDivision(divisionId).stream().map(grupoMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}/groups/lang/{languageCode}")
	public @ResponseBody List<GrupoDTO> listByDivisionAndLanguage(@PathVariable @NotNull @Positive Long sectionId,
			@PathVariable @NotNull @Positive Long divisionId, @PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		return grupoService.listByDivisionAndLanguage(divisionId, languageCode).stream().map(grupoMapper::toDTO)
				.toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}/groups/{groupId}")
	public ResponseEntity<GrupoDTO> findByDivisionAndId(@PathVariable @NotNull @Positive Long sectionId,
			@PathVariable @NotNull @Positive Long divisionId, @PathVariable @NotNull @Positive Long groupId) {
		GrupoDTO grupoDTO = grupoService.findById(groupId).map(grupoMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Group not found with ID: " + groupId));
		return ResponseEntity.ok(grupoDTO);
	}
}
