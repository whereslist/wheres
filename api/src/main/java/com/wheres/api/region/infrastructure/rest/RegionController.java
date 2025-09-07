package com.wheres.api.region.infrastructure.rest;

import com.wheres.api.region.application.dto.RegionDTO;
import com.wheres.api.region.application.usecase.FindRegionByIdUseCase;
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
    private final FindRegionByIdUseCase findRegionByIdUseCase;
    private final RegionPresenter regionPresenter;

    public RegionController(ListRegionByCountryAndLanguageUseCase listRegionByLanguageAndCountryUseCase,
                            FindRegionByIdUseCase findRegionByIdUseCase,
                            RegionPresenter regionPresenter) {
        this.listRegionByLanguageAndCountryUseCase = listRegionByLanguageAndCountryUseCase;
        this.findRegionByIdUseCase = findRegionByIdUseCase;
        this.regionPresenter = regionPresenter;
    }

    @GetMapping("/by-country/{countryId}")
    public ResponseEntity<List<RegionDTO>> listByCountryAndLanguage(@PathVariable Long countryId) {
        var domains = listRegionByLanguageAndCountryUseCase.execute(countryId);
        var dto = regionPresenter.toDTO(domains);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{regionId}")
    public ResponseEntity<RegionDTO> findById(@PathVariable Long regionId) {
        var domains = findRegionByIdUseCase.execute(regionId);
        var dto = regionPresenter.toDTO(domains);
        return ResponseEntity.ok(dto);
    }

}
