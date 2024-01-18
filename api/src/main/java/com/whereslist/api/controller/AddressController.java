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

import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Address;
import com.whereslist.api.service.AddressService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class AddressController {
	private final AddressService addressService;

	public AddressController(AddressService addressService) {
		this.addressService = addressService;
	}

	@GetMapping("/public/countries/{countryId}/states/{stateId}/cities/{cityId}/addresses")
	public @ResponseBody List<Address> listByCity(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull @Positive Long stateId, @PathVariable @NotNull @Positive Long cityId) {
		return addressService.listForCity(cityId);
	}

	@GetMapping("/public/countries/{countryId}/states/{stateId}/cities/{cityId}/addresses/{addressId}")
	public ResponseEntity<Address> findById(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull @Positive Long stateId, @PathVariable @NotNull @Positive Long cityId,
			@PathVariable @NotNull @Positive Long addressId) {
		Address address = addressService.findById(addressId).orElseThrow(() -> new RecordNotFoundException(addressId));
		return ResponseEntity.ok(address);
	}

	@PostMapping("/auth/countries/{countryId}/states/{stateId}/cities/{cityId}/addresses")
	public ResponseEntity<Address> create(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull @Positive Long stateId, @PathVariable @NotNull @Positive Long cityId,
			@RequestBody @Valid Address address) {
		Address createdAddress = addressService.create(address);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdAddress);
	}

	@PutMapping("/auth/countries/{countryId}/states/{stateId}/cities/{cityId}/addresses/{addressId}")
	public ResponseEntity<Address> update(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull @Positive Long stateId, @PathVariable @NotNull @Positive Long cityId,
			@PathVariable @NotNull @Positive Long addressId, @RequestBody @Valid Address address) {
		Optional<Address> updatedAddress = addressService.update(addressId, address, cityId);
		return updatedAddress.map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/private/countries/{countryId}/states/{stateId}/cities/{cityId}/addresses/{addressId}")
	public void delete(@PathVariable @NotNull @Positive Long countryId, @PathVariable @NotNull @Positive Long stateId,
			@PathVariable @NotNull @Positive Long cityId, @PathVariable @NotNull @Positive Long addressId) {
		addressService.delete(addressId);
	}
}