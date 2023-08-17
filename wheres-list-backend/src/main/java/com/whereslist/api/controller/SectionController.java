package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.Section;
import com.whereslist.api.service.SectionService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/sections")
public class SectionController {
	private final SectionService sectionService;

	public SectionController(SectionService sectionService) {
		this.sectionService = sectionService;
	}

	@GetMapping
	public @ResponseBody List<Section> list() {
		return sectionService.list();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Section> findById(@PathVariable @NotNull @Positive Long id) {
		Section section = sectionService.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Section not found with ID: " + id));
		return ResponseEntity.ok(section);
	}
}
