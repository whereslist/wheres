package com.whereslist.api.alias.boundary;

import com.whereslist.api.alias.AliasService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public final class AliasController {
    private final AliasService aliasService;

    public AliasController(AliasService aliasService) {
        this.aliasService = aliasService;
    }

    @GetMapping("/public/aliases/{aliasName}")
    public boolean isAliasNameExists(@PathVariable @NotBlank String aliasName) {
        return aliasService.isAliasNameExists(aliasName);
    }

    @GetMapping("/public/aliases/{aliasName}/type")
    public String getAliasType(@PathVariable @NotBlank String aliasName) {
        return aliasService.getAliasType(aliasName);
    }
}
