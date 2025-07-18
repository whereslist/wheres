package com.wheres.api.addressLine.infrastructure.rest;

import com.wheres.api.addressLine.application.usecase.FindAddressLineByCodeAndCountryIdUseCase;
import com.wheres.api.addressLine.domain.entity.AddressLine;
import com.wheres.api.postalCode.application.dto.PostalCodeRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AddressLineController {
    private final FindAddressLineByCodeAndCountryIdUseCase findAddressLineByCodeAndCountryIdUseCase;

    public AddressLineController(FindAddressLineByCodeAndCountryIdUseCase findAddressLineByCodeAndCountryIdUseCase) {
        this.findAddressLineByCodeAndCountryIdUseCase = findAddressLineByCodeAndCountryIdUseCase;
    }

    @PostMapping("/public/address-lines/by-code-and-country")
    ResponseEntity<AddressLine> findByCodeAndCountryId(@RequestBody PostalCodeRequestDTO dto) {
        var addressLineOptional = findAddressLineByCodeAndCountryIdUseCase.execute(dto.code(), dto.countryId());
        return addressLineOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

}
