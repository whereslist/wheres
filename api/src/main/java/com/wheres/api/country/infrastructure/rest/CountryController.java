package com.wheres.api.country.infrastructure.rest;

import com.wheres.api.country.application.dto.CountryResponseDTO;
import com.wheres.api.country.application.usecase.FindCountryByIdUseCase;
import com.wheres.api.country.application.usecase.ListCountryByLanguageUseCase;
import com.wheres.api.country.infrastructure.presenter.CountryPresenter;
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
    private final CountryPresenter countryPresenter;

    public CountryController(FindCountryByIdUseCase findCountryByIdUseCase,
                             ListCountryByLanguageUseCase listCountryByLanguageUseCase,
                             CountryPresenter countryPresenter) {
        this.findCountryByIdUseCase = findCountryByIdUseCase;
        this.listCountryByLanguageUseCase = listCountryByLanguageUseCase;
        this.countryPresenter = countryPresenter;
    }

    @GetMapping
    public List<CountryResponseDTO> listByLanguage() {
        var countriesDomain = listCountryByLanguageUseCase.execute();
        return countryPresenter.toDTO(countriesDomain);
    }

    @GetMapping("/{countryId}")
    public ResponseEntity<CountryResponseDTO> findById(@PathVariable Long countryId) {
        var countryDomain = findCountryByIdUseCase.execute(countryId);
        var dto = countryPresenter.toDTO(countryDomain);
        return ResponseEntity.ok(dto);
    }

}
