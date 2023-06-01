package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.Establishment;
import com.whereslist.api.service.EstablishmentService;

@RestController
@RequestMapping("/establishments")
public class EstablishmentController {
	private final EstablishmentService establishmentService;

	public EstablishmentController(EstablishmentService establishmentService) {
		this.establishmentService = establishmentService;
	}
	
	@GetMapping
	public @ResponseBody List<Establishment> list() {
		return establishmentService.list();
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Establishment> findById(@PathVariable Long id) {
		return establishmentService.findById(id).map(recordFound -> ResponseEntity.ok().body(recordFound))
				.orElse(ResponseEntity.notFound().build());
	}

}
