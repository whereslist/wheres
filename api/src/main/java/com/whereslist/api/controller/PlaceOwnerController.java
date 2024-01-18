package com.whereslist.api.controller;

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
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.PlaceOwnerRequestDTO;
import com.whereslist.api.model.PlaceOwner;
import com.whereslist.api.service.PlaceOwnerService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class PlaceOwnerController {
	private final PlaceOwnerService placeOwnerService;

	public PlaceOwnerController(PlaceOwnerService placeOwnerService) {
		this.placeOwnerService = placeOwnerService;

	}

	@GetMapping("/private/accounts/place-owners/{ownerId}")
	public ResponseEntity<PlaceOwner> findById(@PathVariable @NotNull @Positive Long ownerId) {
		return placeOwnerService.findById(ownerId).map(recordFound -> ResponseEntity.ok().body(recordFound))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/auth/accounts/place-owners")
	public ResponseEntity<PlaceOwner> create(
			@RequestBody @Valid PlaceOwnerRequestDTO placeOwnerRequestDTO) {

		PlaceOwner createdOwner = placeOwnerService.create(placeOwnerRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdOwner);
	}

	@PutMapping("/private/accounts/place-owners/{ownerId}")
	public ResponseEntity<PlaceOwner> update(@PathVariable @NotNull @Positive Long ownerId,
			@RequestBody @Valid PlaceOwnerRequestDTO placeOwnerRequestDTO) {
		Optional<PlaceOwner> updatedOwnerAccount = placeOwnerService.update(ownerId,
				placeOwnerRequestDTO);
		return updatedOwnerAccount.map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/private/accounts/place-owners/{ownerId}")
	public ResponseEntity<Void> delete(@PathVariable @NotNull @Positive Long ownerId) {
		if (placeOwnerService.delete(ownerId)) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();
	}

}
