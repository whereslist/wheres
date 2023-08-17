package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.Classe;
import com.whereslist.api.service.ClasseService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/classes")
public class ClasseController {
	private final ClasseService classeService;

	public ClasseController(ClasseService classeService) {
		this.classeService = classeService;
	}

	@GetMapping
	public @ResponseBody List<Classe> list() {
		return classeService.list();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Classe> findById(@PathVariable @NotNull @Positive Long id) {
		Classe classe = classeService.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Classe not found with ID: " + id));
		return ResponseEntity.ok(classe);
	}
	
}
