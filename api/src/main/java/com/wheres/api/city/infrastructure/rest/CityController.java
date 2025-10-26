package com.wheres.api.city.infrastructure.rest;

import com.wheres.api.city.application.dto.CityDTO;
import com.wheres.api.city.application.usecase.ListCityByRegionUseCase;
import com.wheres.api.city.infrastructure.presenter.CityPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/cities")
public class CityController {
    private final ListCityByRegionUseCase listCityByRegionUseCase;
    private final CityPresenter cityPresenter;

    public CityController(ListCityByRegionUseCase listCityByRegionUseCase,
                          CityPresenter cityPresenter) {
        this.listCityByRegionUseCase = listCityByRegionUseCase;
        this.cityPresenter = cityPresenter;
    }

    @GetMapping("/by-region/{regionCode}")
    public ResponseEntity<List<CityDTO>> listByRegion(@PathVariable String regionCode) {
        var citiesDomain = this.listCityByRegionUseCase.execute(regionCode);
        var dto = this.cityPresenter.toDTO(citiesDomain);
        return ResponseEntity.ok(dto);
    }

}
