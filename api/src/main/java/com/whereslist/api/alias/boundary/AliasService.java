package com.whereslist.api.alias.boundary;

import com.whereslist.api.alias.entity.Alias;

public interface AliasService {

    boolean isAliasNameExists(String aliasName);

    String getAliasType(String aliasName);

    Alias create(AliasRequestDTO aliasRequestDTO);

}
