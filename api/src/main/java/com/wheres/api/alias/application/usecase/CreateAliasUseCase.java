package com.wheres.api.alias.application.usecase;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class CreateAliasUseCase {
    private final AliasRepository aliasRepository;

    public CreateAliasUseCase(AliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public Alias execute(String aliasName, String aliasTypeValue) {
        aliasRepository.findByAliasName(aliasName).ifPresent(a -> {
            throw new ElementAlreadyPresentException(aliasName);
        });

        var alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.of(aliasTypeValue))
                .build();
        return aliasRepository.save(alias);
    }
}
