package com.whereslist.api.addressLine;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.postalCode.PostalCodeRequestDTO;

@RestController
@RequestMapping("/api")
public class AddressLineController {
	private final AddressLineService addressLineService;

	public AddressLineController(AddressLineService addressLineService) {
		this.addressLineService = addressLineService;
	}

	@PostMapping("/public/address-lines/by-postal-code-and-country")
	ResponseEntity<AddressLine> findByPostalCodeAndCountryId(@RequestBody PostalCodeRequestDTO postalCodeRequestDTO) {
		Optional<AddressLine> addressLineOptional = addressLineService
				.findByPostalCodeAndCountryId(postalCodeRequestDTO);
		return addressLineOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

}
