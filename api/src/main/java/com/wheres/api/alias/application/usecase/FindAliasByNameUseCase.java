package com.wheres.api.alias.application.usecase;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class FindAliasByNameUseCase {
    private final AliasRepository aliasRepository;

    public FindAliasByNameUseCase(AliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public Alias execute(String aliasName) {
        return aliasRepository.findByAliasName(aliasName).orElseThrow(() -> new RecordNotFoundException(aliasName));
    }
}
