package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.ClasseDTO;
import com.whereslist.api.dto.mapper.ClasseMapper;
import com.whereslist.api.service.ClasseService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class ClasseController {
	private final ClasseService classeService;
	private final ClasseMapper classeMapper;

	public ClasseController(ClasseService classeService, ClasseMapper classeMapper) {
		this.classeService = classeService;
		this.classeMapper = classeMapper;
	}

	@GetMapping("/classes")
	public @ResponseBody List<ClasseDTO> list() {
		return classeService.list().stream().map(classeMapper::toDTO).toList();
	}

	@GetMapping("/classes/{classeId}")
	public ResponseEntity<ClasseDTO> findById(@PathVariable @NotNull @Positive Long classeId) {
		ClasseDTO classeDTO = classeService.findById(classeId).map(classeMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Class not found with ID: " + classeId));
		return ResponseEntity.ok(classeDTO);
	}

	@GetMapping("/classes/lang/{languageCode}")
	public @ResponseBody List<ClasseDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return classeService.listByLanguage(languageCode).stream().map(classeMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}/groups/{groupId}/classes")
	public @ResponseBody List<ClasseDTO> listByGrupo(@PathVariable @NotNull @Positive Long sectionId,
			@PathVariable @NotNull @Positive Long divisionId, @PathVariable @NotNull @Positive Long groupId) {
		return classeService.listByGrupo(groupId).stream().map(classeMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}/groups/{groupId}/classes/lang/{languageCode}")
	public @ResponseBody List<ClasseDTO> listByGrupoAndLanguage(@PathVariable @NotNull @Positive Long sectionId,
			@PathVariable @NotNull @Positive Long divisionId, @PathVariable @NotNull @Positive Long groupId,
			@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		return classeService.listByGrupoAndLanguage(groupId, languageCode).stream().map(classeMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}/groups/{groupId}/classes/{classeId}")
	public ResponseEntity<ClasseDTO> findById(@PathVariable @NotNull @Positive Long sectionId,
			@PathVariable @NotNull @Positive Long divisionId, @PathVariable @NotNull @Positive Long groupId,
			@PathVariable @NotNull @Positive Long classeId) {
		ClasseDTO classeDTO = classeService.findById(classeId).map(classeMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Class not found with ID: " + classeId));
		return ResponseEntity.ok(classeDTO);
	}

}
