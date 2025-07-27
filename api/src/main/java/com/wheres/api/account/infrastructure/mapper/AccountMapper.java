package com.wheres.api.account.infrastructure.mapper;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.infrastructure.persistence.AccountEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    Account toDomain(AccountEntity accountEntity);

    AccountEntity toEntity(Account account);

}
