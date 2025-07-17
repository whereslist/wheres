package com.whereslist.api.city.infrastructure.rest;

import com.whereslist.api.city.application.dto.CityResponseDTO;
import com.whereslist.api.city.application.usecase.FindCityByIdUseCase;
import com.whereslist.api.city.application.usecase.ListCityByStateAndLanguageUseCase;
import com.whereslist.api.city.infrastructure.presenter.CityPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/cities")
public class CityController {
    private final ListCityByStateAndLanguageUseCase listCityByStateAndLanguageUseCase;
    private final FindCityByIdUseCase findCityByIdUseCase;
    private final CityPresenter cityPresenter;

    public CityController(ListCityByStateAndLanguageUseCase listCityByStateAndLanguageUseCase,
                          FindCityByIdUseCase findCityByIdUseCase,
                          CityPresenter cityPresenter) {
        this.listCityByStateAndLanguageUseCase = listCityByStateAndLanguageUseCase;
        this.findCityByIdUseCase = findCityByIdUseCase;
        this.cityPresenter = cityPresenter;
    }

    @GetMapping("/by-state/{stateId}")
    public List<CityResponseDTO> listByStateAndLanguage(@PathVariable Long stateId) {
        var citiesDomain = this.listCityByStateAndLanguageUseCase.execute(stateId);
        return this.cityPresenter.toDTO(citiesDomain);
    }

    @GetMapping("/{cityId}")
    public ResponseEntity<CityResponseDTO> findById(@PathVariable Long cityId) {
        var cityDomain = this.findCityByIdUseCase.execute(cityId);
        var dto = this.cityPresenter.toDTO(cityDomain);
        return ResponseEntity.ok(dto);
    }

}
