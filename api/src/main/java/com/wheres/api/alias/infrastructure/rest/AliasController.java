package com.wheres.api.alias.infrastructure.rest;

import com.wheres.api.alias.application.dto.AliasResponseDTO;
import com.wheres.api.alias.application.usecase.CheckAliasAvailabilityUseCase;
import com.wheres.api.alias.application.usecase.FindAliasByNameUseCase;
import com.wheres.api.alias.infrastructure.presenter.AliasPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public final class AliasController {
    private final FindAliasByNameUseCase findAliasByNameUseCase;
    private final CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase;
    private final AliasPresenter aliasPresenter;

    public AliasController(FindAliasByNameUseCase findAliasByNameUseCase,
                           CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase,
                           AliasPresenter aliasPresenter) {
        this.findAliasByNameUseCase = findAliasByNameUseCase;
        this.checkAliasAvailabilityUseCase = checkAliasAvailabilityUseCase;
        this.aliasPresenter = aliasPresenter;
    }

    @GetMapping("/public/aliases/{aliasName}")
    public ResponseEntity<AliasResponseDTO> findAliasByName(@PathVariable String aliasName) {
        var aliasDomain = findAliasByNameUseCase.execute(aliasName);
        var aliasDTO = aliasPresenter.toDTO(aliasDomain);
        return ResponseEntity.ok(aliasDTO);
    }

    @GetMapping("/public/aliases/check-availability")
    public ResponseEntity<Map<String, Boolean>> checkAvailability(@RequestParam String name) {
        boolean isAvailable = checkAliasAvailabilityUseCase.execute(name);
        return ResponseEntity.ok(Map.of("available", isAvailable));
    }
}