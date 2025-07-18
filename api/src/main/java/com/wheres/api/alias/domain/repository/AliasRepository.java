package com.wheres.api.alias.domain.repository;

import com.wheres.api.alias.domain.entity.Alias;

import java.util.Optional;

public interface AliasRepository {
    Optional<Alias> findByAliasName(String aliasName);

    Alias save(Alias alias);

}
