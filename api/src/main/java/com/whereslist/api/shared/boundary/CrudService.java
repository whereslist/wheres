package com.whereslist.api.shared.boundary;

public interface CrudService<REQ, RES, ALIAS> {

    RES findByAliasName(ALIAS alias);

    void create(REQ entity);

    void delete(ALIAS alias);
}