package com.wheres.api.locality.infrastructure.rest;

import com.wheres.api.locality.application.dto.LocalityDTO;
import com.wheres.api.locality.application.usecase.ListLocalityByCityAndLanguageUseCase;
import com.wheres.api.locality.infrastructure.presenter.LocalityPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/localities")
public class LocalityController {
    private final ListLocalityByCityAndLanguageUseCase listLocalityByCityAndLanguageUseCase;
    private final LocalityPresenter localityPresenter;

    public LocalityController(ListLocalityByCityAndLanguageUseCase listLocalityByCityAndLanguageUseCase,
                              LocalityPresenter localityPresenter) {
        this.listLocalityByCityAndLanguageUseCase = listLocalityByCityAndLanguageUseCase;
        this.localityPresenter = localityPresenter;
    }

    @GetMapping("/by-city/{cityId}")
    ResponseEntity<List<LocalityDTO>> listByCityAndLanguage(@PathVariable Long cityId) {
        var domain = listLocalityByCityAndLanguageUseCase.execute(cityId);
        var dto = localityPresenter.toDTO(domain);
        return ResponseEntity.ok(dto);
    }

}
