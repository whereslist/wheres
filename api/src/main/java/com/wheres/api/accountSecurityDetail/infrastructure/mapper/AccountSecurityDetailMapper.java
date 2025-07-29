package com.wheres.api.accountSecurityDetail.infrastructure.mapper;

import com.wheres.api.accountSecurityDetail.domain.entity.AccountSecurityDetail;
import com.wheres.api.accountSecurityDetail.infrastructure.persistence.AccountSecurityDetailEntity;
import com.wheres.api.nationality.infrastructure.mapper.NationalityMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {NationalityMapper.class})
public interface AccountSecurityDetailMapper {
    @Mapping(target = "nationality", source = "nationalityEntity")
    @Mapping(target = "account", ignore = true)
    AccountSecurityDetail toDomain(AccountSecurityDetailEntity accountSecurityDetailEntity);

    @Mapping(target = "nationalityEntity", source = "nationality")
    @Mapping(target = "accountEntity", ignore = true)
    AccountSecurityDetailEntity toEntity(AccountSecurityDetail accountSecurityDetail);
}
