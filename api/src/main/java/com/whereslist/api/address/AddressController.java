package com.whereslist.api.address;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.shared.exception.RecordNotFoundException;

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

	@GetMapping("/public/addresses/{addressId}")
	public ResponseEntity<Address> findById(@PathVariable @NotNull @Positive @NonNull Long addressId) {
		Address address = addressService.findById(addressId).orElseThrow(() -> new RecordNotFoundException(addressId));
		return ResponseEntity.ok(address);
	}

	@GetMapping("/public/addresses/by-district/{districtId}")
	public @ResponseBody List<Address> listByDistrict(@PathVariable @NotNull @Positive @NonNull Long districtId) {
		return addressService.listByDistrict(districtId);
	}

	@PostMapping("/auth/addresses")
	public ResponseEntity<Address> create(@RequestBody @Valid AddressRequestDTO addressRequestDTO) {
		Address createdAddress = addressService.create(addressRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdAddress);
	}

	@PutMapping("/auth/countries/{countryId}/states/{stateId}/cities/{cityId}/addresses/{addressId}")
	public ResponseEntity<Address> update(@PathVariable @NotNull @Positive Long countryId,
			@PathVariable @NotNull @Positive Long stateId, @PathVariable @NotNull @Positive @NonNull Long cityId,
			@PathVariable @NotNull @Positive @NonNull Long addressId, @RequestBody @Valid Address address) {
		Optional<Address> updatedAddress = addressService.update(addressId, address, cityId);
		return updatedAddress.map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/private/addresses/{addressId}")
	public void delete(@PathVariable @NotNull @Positive @NonNull Long addressId) {
		addressService.delete(addressId);
	}

}