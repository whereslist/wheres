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

import com.whereslist.api.dto.AccountPlaceOwnerRequestDTO;
import com.whereslist.api.model.AccountPlaceOwner;
import com.whereslist.api.service.AccountPlaceOwnerService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class AccountPlaceOwnerController {
	private final AccountPlaceOwnerService accountPlaceOwnerService;

	public AccountPlaceOwnerController(AccountPlaceOwnerService accountPlaceOwnerService) {
		this.accountPlaceOwnerService = accountPlaceOwnerService;

	}

	@GetMapping("/private/accounts/place-owners/{ownerId}")
	public ResponseEntity<AccountPlaceOwner> findById(@PathVariable @NotNull @Positive Long ownerId) {
		return accountPlaceOwnerService.findById(ownerId).map(recordFound -> ResponseEntity.ok().body(recordFound))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/auth/accounts/place-owners")
	public ResponseEntity<AccountPlaceOwner> create(
			@RequestBody @Valid AccountPlaceOwnerRequestDTO accountPlaceOwnerRequestDTO) {

		AccountPlaceOwner createdOwner = accountPlaceOwnerService.create(accountPlaceOwnerRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdOwner);
	}

	@PutMapping("/private/accounts/place-owners/{ownerId}")
	public ResponseEntity<AccountPlaceOwner> update(@PathVariable @NotNull @Positive Long ownerId,
			@RequestBody @Valid AccountPlaceOwnerRequestDTO accountPlaceOwnerRequestDTO) {
		Optional<AccountPlaceOwner> updatedOwnerAccount = accountPlaceOwnerService.update(ownerId,
				accountPlaceOwnerRequestDTO);
		return updatedOwnerAccount.map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/private/accounts/place-owners/{ownerId}")
	public ResponseEntity<Void> delete(@PathVariable @NotNull @Positive Long ownerId) {
		if (accountPlaceOwnerService.delete(ownerId)) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();
	}

}
