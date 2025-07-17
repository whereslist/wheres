package com.whereslist.api.shared.domain.repository;

public interface CrudRepository<REQ, RES, ALIAS> {

    RES findByAliasName(ALIAS alias);

    void create(REQ entity);

    void delete(ALIAS alias);
}