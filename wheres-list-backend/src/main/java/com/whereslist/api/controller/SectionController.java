package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.SectionDTO;
import com.whereslist.api.dto.mapper.SectionMapper;
import com.whereslist.api.service.SectionService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class SectionController {
	private final SectionService sectionService;
	private final SectionMapper sectionMapper;

	public SectionController(SectionService sectionService, SectionMapper sectionMapper) {
		this.sectionService = sectionService;
		this.sectionMapper = sectionMapper;
	}

	@GetMapping("/sections")
	public @ResponseBody List<SectionDTO> list() {
		return sectionService.list().stream().map(sectionMapper::toDTO).toList();
	}
	
	@GetMapping("/sections/{sectionId}")
	public ResponseEntity<SectionDTO> findById(@PathVariable @NotNull @Positive Long sectionId) {
		SectionDTO sectionDTO = sectionService.findById(sectionId).map(sectionMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Section not found with ID: " + sectionId));
		return ResponseEntity.ok(sectionDTO);
	}

	@GetMapping("/sections/lang/{languageCode}")
	public @ResponseBody List<SectionDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return sectionService.listByLanguage(languageCode).stream().map(sectionMapper::toDTO).toList();
	}

}
