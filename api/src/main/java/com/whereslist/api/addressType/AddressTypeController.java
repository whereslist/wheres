package com.whereslist.api.addressType;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/public/address-types")
public final class AddressTypeController {
	private final AddressTypeService addressTypeService;
	private final AddressTypeResponseMapper addressTypeResponseMapper;

	public AddressTypeController(AddressTypeService addressTypeService,
			AddressTypeResponseMapper addressTypeResponseMapper) {
		this.addressTypeService = addressTypeService;
		this.addressTypeResponseMapper = addressTypeResponseMapper;
	}

	@GetMapping
	public @ResponseBody List<AddressTypeResponseDTO> list() {
		return addressTypeService.list().stream().map(addressTypeResponseMapper::toDTO).toList();
	}

	@GetMapping("/lang/{languageCode}")
	public @ResponseBody List<AddressTypeResponseDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return addressTypeService.listByLanguage(languageCode).stream().map(addressTypeResponseMapper::toDTO).toList();
	}

}
