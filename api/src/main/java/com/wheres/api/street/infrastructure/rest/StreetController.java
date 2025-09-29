package com.wheres.api.street.infrastructure.rest;

import com.wheres.api.street.application.usecase.FindStreetByCodeAndCountryIdUseCase;
import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.postalCode.application.dto.PostalCodeDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StreetController {
    private final FindStreetByCodeAndCountryIdUseCase findStreetByCodeAndCountryIdUseCase;

    public StreetController(FindStreetByCodeAndCountryIdUseCase findStreetByCodeAndCountryIdUseCase) {
        this.findStreetByCodeAndCountryIdUseCase = findStreetByCodeAndCountryIdUseCase;
    }

    @PostMapping("/public/streets/by-code-and-country")
    ResponseEntity<Street> findByCodeAndCountryId(@RequestBody PostalCodeDTO dto) {
        var streetOptional = findStreetByCodeAndCountryIdUseCase.execute(dto.code(), dto.countryId());
        return streetOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

}
