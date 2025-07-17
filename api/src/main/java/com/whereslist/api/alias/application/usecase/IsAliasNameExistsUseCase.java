package com.whereslist.api.alias.application.usecase;

import com.whereslist.api.alias.domain.repository.AliasRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class IsAliasNameExistsUseCase {
    private final AliasRepository aliasRepository;

    public IsAliasNameExistsUseCase(AliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public boolean execute(String aliasName) {
        return aliasRepository.isAliasNameExists(aliasName);
    }
}
