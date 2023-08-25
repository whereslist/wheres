package com.whereslist.api.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.Address;
import com.whereslist.api.model.Category;
import com.whereslist.api.model.Establishment;
import com.whereslist.api.service.AddressService;
import com.whereslist.api.service.CategoryService;
import com.whereslist.api.service.EstablishmentService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/establishments")
public class EstablishmentController {
	private final EstablishmentService establishmentService;
	private final AddressService addressService;
	private final CategoryService categoryService;

	public EstablishmentController(EstablishmentService establishmentService, AddressService addressService, CategoryService categoryService) {
		this.establishmentService = establishmentService;
		this.addressService = addressService;
		this.categoryService = categoryService;
	}

	@GetMapping
	public @ResponseBody List<Establishment> list() {
		return establishmentService.list();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Establishment> findById(@PathVariable @NotNull @Positive Long id) {
		return establishmentService.findById(id).map(recordFound -> ResponseEntity.ok().body(recordFound))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Establishment> create(@RequestBody @Valid Establishment establishment) {
		Address savedAddress = addressService.create(establishment.getAddress());
        establishment.setAddress(savedAddress);
        Category category = categoryService.findById(establishment.getCategory().getId()).orElseThrow();
        establishment.setCategory(category);
		Establishment createdEstablishment = establishmentService.create(establishment);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdEstablishment);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Establishment> update(@PathVariable @NotNull @Positive Long id,
			@RequestBody @Valid Establishment establishment) {
		Optional<Establishment> updatedEstablishment = establishmentService.update(id, establishment);
		return updatedEstablishment.map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable @NotNull @Positive Long id) {
		if (establishmentService.delete(id)) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();
	}

}
