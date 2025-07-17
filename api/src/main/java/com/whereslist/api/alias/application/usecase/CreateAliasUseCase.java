package com.whereslist.api.alias.application.usecase;

import com.whereslist.api.alias.domain.entity.Alias;
import com.whereslist.api.alias.domain.repository.AliasRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class CreateAliasUseCase {
    private final AliasRepository aliasRepository;

    public CreateAliasUseCase(AliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public Alias execute(String aliasName, String aliasType) {
        var alias = new Alias(null, aliasName, aliasType);
        return aliasRepository.save(alias);
    }
}
