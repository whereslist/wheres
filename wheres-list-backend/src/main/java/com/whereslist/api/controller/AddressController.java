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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.Address;
import com.whereslist.api.model.City;
import com.whereslist.api.service.AddressService;
import com.whereslist.api.service.CityService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {
	private final AddressService addressService;
	private final CityService cityService;

	public AddressController(AddressService addressService, CityService cityService) {
		this.addressService = addressService;
		this.cityService = cityService;
	}

	@GetMapping
	public @ResponseBody List<Address> list() {
		return addressService.list();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Address> findById(@PathVariable @NotNull @Positive Long id) {
		Address address = addressService.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Address not found with ID: " + id));

		return ResponseEntity.ok(address);
	}

	@PostMapping
	public ResponseEntity<Address> create(@RequestBody @Valid Address address, @RequestParam @NotNull @Positive Long cityId) {
		City city = cityService.findById(cityId)
				.orElseThrow(() -> new EntityNotFoundException("City not found with ID: " + cityId));
		address.setCity(city);
		Address createdAddress = addressService.create(address);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdAddress);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Address> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid Address address,
			@RequestParam Long cityId) {
		Optional<Address> updatedAddress = addressService.update(id, address, cityId);
		return updatedAddress.map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public void delete(@PathVariable @NotNull @Positive Long id) {
		addressService.delete(id);
	}
}