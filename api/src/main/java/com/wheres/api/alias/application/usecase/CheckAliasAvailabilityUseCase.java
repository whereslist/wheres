package com.wheres.api.alias.application.usecase;

import com.wheres.api.alias.domain.repository.AliasRepository;
import org.springframework.stereotype.Service;

@Service
public class CheckAliasAvailabilityUseCase {

    private final AliasRepository aliasRepository;

    public CheckAliasAvailabilityUseCase(AliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    /**
     * Checks if an alias is available for use.
     *
     * @param aliasName The name of the alias to check.
     * @return true if the alias is available, false otherwise.
     */
    public boolean execute(String aliasName) {
        return !aliasRepository.existsByAliasName(aliasName);
    }
}
