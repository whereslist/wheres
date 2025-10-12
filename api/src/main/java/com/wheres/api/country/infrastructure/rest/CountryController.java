package com.wheres.api.country.infrastructure.rest;

import com.wheres.api.country.application.dto.CountryDTO;
import com.wheres.api.country.application.usecase.FindCountryByCountryCodeUseCase;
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
    private final FindCountryByCountryCodeUseCase findCountryByCountryCodeUseCase;
    private final ListCountryByLanguageUseCase listCountryByLanguageUseCase;
    private final CountryPresenter countryPresenter;

    public CountryController(FindCountryByCountryCodeUseCase findCountryByCountryCodeUseCase,
                             ListCountryByLanguageUseCase listCountryByLanguageUseCase,
                             CountryPresenter countryPresenter) {
        this.findCountryByCountryCodeUseCase = findCountryByCountryCodeUseCase;
        this.listCountryByLanguageUseCase = listCountryByLanguageUseCase;
        this.countryPresenter = countryPresenter;
    }

    @GetMapping
    public List<CountryDTO> listByLanguage() {
        var countriesDomain = listCountryByLanguageUseCase.execute();
        return countryPresenter.toDTO(countriesDomain);
    }

    @GetMapping("/{countryCode}")
    public ResponseEntity<CountryDTO> findByCode(@PathVariable String countryCode) {
        var countryDomain = findCountryByCountryCodeUseCase.execute(countryCode);
        var dto = countryPresenter.toDTO(countryDomain);
        return ResponseEntity.ok(dto);
    }

}
