package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.Grupo;
import com.whereslist.api.service.GrupoService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/groups")
public class GrupoController {
	private final GrupoService grupoService;
	
	public GrupoController(GrupoService grupoService) {
		this.grupoService = grupoService;
	}

	@GetMapping
	public @ResponseBody List<Grupo> list() {
		return grupoService.list();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Grupo> findById(@PathVariable @NotNull @Positive Long id) {
		Grupo grupo = grupoService.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Group not found with ID: " + id));
		return ResponseEntity.ok(grupo);
	}
}
