package com.whereslist.api.district.infrastructure.rest;

import com.whereslist.api.district.application.dto.DistrictResponseDTO;
import com.whereslist.api.district.application.usecase.ListDistrictByCityAndLanguageUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/districts")
public class DistrictController {
    private final ListDistrictByCityAndLanguageUseCase listDistrictByCityAndLanguageUseCase;

    public DistrictController(ListDistrictByCityAndLanguageUseCase listDistrictByCityAndLanguageUseCase) {
        this.listDistrictByCityAndLanguageUseCase = listDistrictByCityAndLanguageUseCase;
    }

    @GetMapping("/by-city/{cityId}")
    List<DistrictResponseDTO> listByCityAndLanguage(@PathVariable Long cityId) {
        return listDistrictByCityAndLanguageUseCase.executeAsDto(cityId);
    }

}
