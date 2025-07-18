package com.wheres.api.alias.domain.repository;

import com.wheres.api.alias.domain.entity.Alias;

public interface AliasRepository {

    boolean isAliasNameExists(String aliasName);

    String getAliasType(String aliasName);

    Alias save(Alias alias);

}
