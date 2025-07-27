package com.wheres.api.district.infrastructure.rest;

import com.wheres.api.district.application.dto.DistrictDTO;
import com.wheres.api.district.application.usecase.ListDistrictByCityAndLanguageUseCase;
import com.wheres.api.district.infrastructure.presenter.DistrictPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/districts")
public class DistrictController {
    private final ListDistrictByCityAndLanguageUseCase listDistrictByCityAndLanguageUseCase;
    private final DistrictPresenter districtPresenter;

    public DistrictController(ListDistrictByCityAndLanguageUseCase listDistrictByCityAndLanguageUseCase,
                              DistrictPresenter districtPresenter) {
        this.listDistrictByCityAndLanguageUseCase = listDistrictByCityAndLanguageUseCase;
        this.districtPresenter = districtPresenter;
    }

    @GetMapping("/by-city/{cityId}")
    ResponseEntity<List<DistrictDTO>> listByCityAndLanguage(@PathVariable Long cityId) {
        var domain = listDistrictByCityAndLanguageUseCase.execute(cityId);
        var dto = districtPresenter.toDTO(domain);
        return ResponseEntity.ok(dto);
    }

}
