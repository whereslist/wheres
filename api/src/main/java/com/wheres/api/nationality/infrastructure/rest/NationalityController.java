package com.wheres.api.nationality.infrastructure.rest;

import com.wheres.api.nationality.application.dto.NationalityDTO;
import com.wheres.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.wheres.api.nationality.application.usecase.ListNationalityByLanguageUseCase;
import com.wheres.api.nationality.infrastructure.presenter.NationalityPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/public/nationalities")
public class NationalityController {
    private final FindNationalityByIdUseCase findNationalityByIdUseCase;
    private final ListNationalityByLanguageUseCase listNationalityByLanguageUseCase;
    private final NationalityPresenter nationalityPresenter;

    public NationalityController(FindNationalityByIdUseCase findNationalityByIdUseCase,
                                 ListNationalityByLanguageUseCase listNationalityByLanguageUseCase,
                                 NationalityPresenter nationalityPresenter) {
        this.findNationalityByIdUseCase = findNationalityByIdUseCase;
        this.listNationalityByLanguageUseCase = listNationalityByLanguageUseCase;
        this.nationalityPresenter = nationalityPresenter;
    }

    @GetMapping
    public ResponseEntity<List<NationalityDTO>> listByLanguage() {
        var nationalitiesDomain = listNationalityByLanguageUseCase.execute();
        var dto = nationalityPresenter.toDTO(nationalitiesDomain);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{nationalityId}")
    public ResponseEntity<NationalityDTO> findById(@PathVariable UUID nationalityId) {
        var nationalityDomain = findNationalityByIdUseCase.execute(nationalityId);
        var dto = nationalityPresenter.toDTO(nationalityDomain);
        return ResponseEntity.ok(dto);
    }
}
