package com.wheres.api.alias.application.usecase;

import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import org.springframework.stereotype.Service;

@Service
public class ValidateAliasUniquenessUseCase {
    private final AliasRepository aliasRepository;

    public ValidateAliasUniquenessUseCase(AliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    /**
     * Checks if an alias name already exists in the system.
     * Throws an exception if the alias is already in use.
     *
     * @param aliasName The alias name to be checked.
     * @throws ElementAlreadyPresentException if the alias already exists.
     */
    public void execute(String aliasName) {
        if (aliasRepository.existsByAliasName(aliasName)) {
            throw new ElementAlreadyPresentException(aliasName);
        }
    }
}