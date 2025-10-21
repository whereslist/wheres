package com.wheres.api.region.infrastructure.rest;

import com.wheres.api.region.application.dto.RegionResponseDTO;
import com.wheres.api.region.application.usecase.ListRegionByCountryAndLanguageUseCase;
import com.wheres.api.region.infrastructure.presenter.RegionPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/regions")
public class RegionController {
    private final ListRegionByCountryAndLanguageUseCase listRegionByLanguageAndCountryUseCase;
    private final RegionPresenter regionPresenter;

    public RegionController(ListRegionByCountryAndLanguageUseCase listRegionByLanguageAndCountryUseCase,
                            RegionPresenter regionPresenter) {
        this.listRegionByLanguageAndCountryUseCase = listRegionByLanguageAndCountryUseCase;
        this.regionPresenter = regionPresenter;
    }

    @GetMapping("/by-country/{countryCode}")
    public ResponseEntity<List<RegionResponseDTO>> listByCountryAndLanguage(@PathVariable String countryCode) {
        var domains = listRegionByLanguageAndCountryUseCase.execute(countryCode);
        var dto = regionPresenter.toResponseDTO(domains);
        return ResponseEntity.ok(dto);
    }

}
