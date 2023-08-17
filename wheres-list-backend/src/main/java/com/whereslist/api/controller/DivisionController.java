package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.Division;
import com.whereslist.api.service.DivisionService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/divisions")
public class DivisionController {
	private final DivisionService divisionService;

	public DivisionController(DivisionService divisionService) {
		this.divisionService = divisionService;
	}
	
	@GetMapping
	public @ResponseBody List<Division> list() {
		return divisionService.list();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Division> findById(@PathVariable @NotNull @Positive Long id) {
		Division division = divisionService.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Section not found with ID: " + id));
		return ResponseEntity.ok(division);
	}
}
