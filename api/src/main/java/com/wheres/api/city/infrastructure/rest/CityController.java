package com.wheres.api.city.infrastructure.rest;

import com.wheres.api.city.application.dto.CityDTO;
import com.wheres.api.city.application.usecase.FindCityByIdUseCase;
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
    private final FindCityByIdUseCase findCityByIdUseCase;
    private final CityPresenter cityPresenter;

    public CityController(ListCityByRegionUseCase listCityByRegionUseCase,
                          FindCityByIdUseCase findCityByIdUseCase,
                          CityPresenter cityPresenter) {
        this.listCityByRegionUseCase = listCityByRegionUseCase;
        this.findCityByIdUseCase = findCityByIdUseCase;
        this.cityPresenter = cityPresenter;
    }

    @GetMapping("/by-region/{regionId}")
    public ResponseEntity<List<CityDTO>> listByRegion(@PathVariable Long regionId) {
        var citiesDomain = this.listCityByRegionUseCase.execute(regionId);
        var dto = this.cityPresenter.toDTO(citiesDomain);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{cityId}")
    public ResponseEntity<CityDTO> findById(@PathVariable Long cityId) {
        var cityDomain = this.findCityByIdUseCase.execute(cityId);
        var dto = this.cityPresenter.toDTO(cityDomain);
        return ResponseEntity.ok(dto);
    }

}
