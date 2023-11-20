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

import com.whereslist.api.dto.OwnerAccountCreateRequestDTO;
import com.whereslist.api.dto.mapper.OwnerAccountCreateRequestMapper;
import com.whereslist.api.model.OwnerAccount;
import com.whereslist.api.service.OwnerAccountService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class OwnerAccountController {
	private final OwnerAccountService ownerAccountService;

	public OwnerAccountController(OwnerAccountService ownerAccountService,
			OwnerAccountCreateRequestMapper ownerAccountCreateRequestMapper) {
		this.ownerAccountService = ownerAccountService;

	}

	@GetMapping("/private/account/owners/{ownerId}")
	public ResponseEntity<OwnerAccount> findById(@PathVariable @NotNull @Positive Long ownerId) {
		return ownerAccountService.findById(ownerId).map(recordFound -> ResponseEntity.ok().body(recordFound))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/auth/account/owners")
	public ResponseEntity<OwnerAccount> create(@RequestBody @Valid OwnerAccountCreateRequestDTO ownerAccountCreateRequestDTO) {

		OwnerAccount createdOwner = ownerAccountService.create(ownerAccountCreateRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdOwner);
	}

	@PutMapping("/private/account/owners/{ownerId}")
	public ResponseEntity<OwnerAccount> update(@PathVariable @NotNull @Positive Long ownerId,
			@RequestBody @Valid OwnerAccount ownerAccount) {
		Optional<OwnerAccount> updatedOwnerAccount = ownerAccountService.update(ownerId, ownerAccount);
		return updatedOwnerAccount.map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/private/account/owners/{ownerId}")
	public ResponseEntity<Void> delete(@PathVariable @NotNull @Positive Long ownerId) {
		if (ownerAccountService.delete(ownerId)) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();
	}

}
