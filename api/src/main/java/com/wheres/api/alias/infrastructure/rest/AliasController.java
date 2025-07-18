package com.wheres.api.alias.infrastructure.rest;

import com.wheres.api.alias.application.dto.AliasResponseDTO;
import com.wheres.api.alias.application.usecase.FindAliasByNameUseCase;
import com.wheres.api.alias.infrastructure.presenter.AliasPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public final class AliasController {
    private final FindAliasByNameUseCase findAliasByNameUseCase;
    private final AliasPresenter aliasPresenter;

    public AliasController(FindAliasByNameUseCase findAliasByNameUseCase, AliasPresenter aliasPresenter) {
        this.findAliasByNameUseCase = findAliasByNameUseCase;
        this.aliasPresenter = aliasPresenter;
    }

    @GetMapping("/public/aliases/{aliasName}")
    public ResponseEntity<AliasResponseDTO> findAliasByName(@PathVariable String aliasName) {
        var aliasDomain = findAliasByNameUseCase.execute(aliasName);
        var aliasDTO = aliasPresenter.toDTO(aliasDomain);
        return ResponseEntity.ok(aliasDTO);
    }
}
