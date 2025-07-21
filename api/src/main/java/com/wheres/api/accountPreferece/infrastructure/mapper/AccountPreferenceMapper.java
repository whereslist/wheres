package com.wheres.api.accountPreferece.infrastructure.mapper;

import com.wheres.api.accountPreferece.domain.entity.AccountPreference;
import com.wheres.api.accountPreferece.infrastructure.persistence.AccountPreferenceEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountPreferenceMapper {

    AccountPreference toDomain(AccountPreferenceEntity accountPreferenceEntity);

    AccountPreferenceEntity toEntity(AccountPreference accountPreference);
}
