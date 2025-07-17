package com.whereslist.api.country.infrastructure.rest;

import com.whereslist.api.country.application.dto.CountryResponseDTO;
import com.whereslist.api.country.application.usecase.FindCountryByIdUseCase;
import com.whereslist.api.country.application.usecase.ListCountryByLanguageUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/countries")
public class CountryController {
    private final FindCountryByIdUseCase findCountryByIdUseCase;
    private final ListCountryByLanguageUseCase listCountryByLanguageUseCase;

    public CountryController(FindCountryByIdUseCase findCountryByIdUseCase,
                             ListCountryByLanguageUseCase listCountryByLanguageUseCase) {
        this.findCountryByIdUseCase = findCountryByIdUseCase;
        this.listCountryByLanguageUseCase = listCountryByLanguageUseCase;
    }

    @GetMapping
    public List<CountryResponseDTO> listByLanguage() {
        return listCountryByLanguageUseCase.executeAsDTO();
    }

    @GetMapping("/{countryId}")
    public ResponseEntity<CountryResponseDTO> findById(@PathVariable Long countryId) {
        var dto = findCountryByIdUseCase.executeAsDTO(countryId);
        return ResponseEntity.ok(dto);
    }

}
