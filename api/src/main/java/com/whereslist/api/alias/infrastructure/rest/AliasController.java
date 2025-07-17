package com.whereslist.api.alias.infrastructure.rest;

import com.whereslist.api.alias.application.usecase.GetAliasTypeUseCase;
import com.whereslist.api.alias.application.usecase.IsAliasNameExistsUseCase;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public final class AliasController {
    private final IsAliasNameExistsUseCase isAliasNameExistsUseCase;
    private final GetAliasTypeUseCase getAliasTypeUseCase;

    public AliasController(IsAliasNameExistsUseCase isAliasNameExistsUseCase,
                           GetAliasTypeUseCase getAliasTypeUseCase) {
        this.isAliasNameExistsUseCase = isAliasNameExistsUseCase;
        this.getAliasTypeUseCase = getAliasTypeUseCase;
    }

    @GetMapping("/public/aliases/{aliasName}")
    public boolean isAliasNameExists(@PathVariable @NotBlank String aliasName) {
        return isAliasNameExistsUseCase.execute(aliasName);
    }

    @GetMapping("/public/aliases/{aliasName}/type")
    public String getAliasType(@PathVariable @NotBlank String aliasName) {
        return getAliasTypeUseCase.execute(aliasName);
    }
}
