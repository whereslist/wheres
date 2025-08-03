package com.wheres.api.accountPreference.infrastructure.mapper;

import com.wheres.api.accountPreference.domain.entity.AccountPreference;
import com.wheres.api.accountPreference.infrastructure.persistence.AccountPreferenceEntity;
import com.wheres.api.language.infrastructure.mapper.LanguageMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {LanguageMapper.class})
public interface AccountPreferenceMapper {

    @Mapping(target = "language", source = "languageEntity")
    @Mapping(target = "account", ignore = true)
    AccountPreference toDomain(AccountPreferenceEntity accountPreferenceEntity);

    @Mapping(target = "languageEntity", source = "language")
    @Mapping(target = "accountEntity", ignore = true)
    AccountPreferenceEntity toEntity(AccountPreference accountPreference);
}
