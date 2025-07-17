package com.whereslist.api.alias.infrastructure.mapper;

import com.whereslist.api.alias.domain.entity.Alias;
import com.whereslist.api.alias.infrastructure.persistence.AliasEntity;
import com.whereslist.api.alias.infrastructure.persistence.AliasType;
import org.springframework.stereotype.Component;

@Component
public final class AliasMapper {

    public static Alias toDomain(AliasEntity entity) {
        if (entity == null) {
            return null;
        }
        var alias = new Alias();
        if (entity.getId() != null) {
            alias.setId(entity.getId());
        }
        if (entity.getAliasName() != null) {
            alias.setAliasName(entity.getAliasName());
        }
        if (entity.getAliasType() != null) {
            alias.setAliasType(entity.getAliasType().getValue());
        }
        return alias;
    }

    public static AliasEntity toEntity(Alias alias) {
        if (alias == null) {
            return null;
        }
        var entity = new AliasEntity();
        if (alias.getId() != null) {
            entity.setId(alias.getId());
        }
        if (alias.getAliasName() != null) {
            entity.setAliasName(alias.getAliasName());
        }
        if (alias.getAliasType() != null) {
            entity.setAliasType(AliasType.convertValue(alias.getAliasType()));
        }
        return entity;
    }

}
