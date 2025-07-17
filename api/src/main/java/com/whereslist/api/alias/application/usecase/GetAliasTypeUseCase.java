package com.whereslist.api.alias.application.usecase;

import com.whereslist.api.alias.domain.repository.AliasRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class GetAliasTypeUseCase {
    private final AliasRepository aliasRepository;

    public GetAliasTypeUseCase(AliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public String execute(String aliasName) {
        return aliasRepository.getAliasType(aliasName);
    }
}
