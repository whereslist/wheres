package com.whereslist.api.nationality.infrastructure.rest;

import com.whereslist.api.nationality.application.dto.NationalityResponseDTO;
import com.whereslist.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.whereslist.api.nationality.application.usecase.ListNationalityByLanguageUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/nationalities")
public class NationalityController {
    private final FindNationalityByIdUseCase findNationalityByIdUseCase;
    private final ListNationalityByLanguageUseCase listNationalityByLanguageUseCase;

    public NationalityController(FindNationalityByIdUseCase findNationalityByIdUseCase,
                                 ListNationalityByLanguageUseCase listNationalityByLanguageUseCase) {
        this.findNationalityByIdUseCase = findNationalityByIdUseCase;
        this.listNationalityByLanguageUseCase = listNationalityByLanguageUseCase;
    }

    @GetMapping
    public List<NationalityResponseDTO> listByLanguage() {
        return listNationalityByLanguageUseCase.executeAsDTO();
    }

    @GetMapping("/{nationalityId}")
    public ResponseEntity<NationalityResponseDTO> findById(@PathVariable Long nationalityId) {
        var dto = findNationalityByIdUseCase.executeAsDto(nationalityId);
        return ResponseEntity.ok(dto);
    }
}
