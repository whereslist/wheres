package com.wheres.api.account.infrastructure.mapper;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.infrastructure.persistence.AccountEntity;
import com.wheres.api.accountPreference.infrastructure.mapper.AccountPreferenceMapper;
import com.wheres.api.accountSecurityDetail.infrastructure.mapper.AccountSecurityDetailMapper;
import com.wheres.api.person.infrastructure.mapper.PersonMapper;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
        componentModel = "spring",
        uses = {
                AccountSecurityDetailMapper.class,
                AccountPreferenceMapper.class,
                PersonMapper.class
        }
)
public interface AccountMapper {
    @Mapping(target = "accountSecurityDetail", source = "accountSecurityDetailEntity")
    @Mapping(target = "accountPreference", source = "accountPreferenceEntity")
    @Mapping(target = "person", source = "personEntity")
    @Mapping(target = "isAccountNonExpired", source = "accountNonExpired")
    @Mapping(target = "isAccountNonLocked", source = "accountNonLocked")
    @Mapping(target = "isCredentialsNonExpired", source = "credentialsNonExpired")
    @Mapping(target = "isEnabled", source = "enabled")
    Account toDomain(AccountEntity accountEntity);

    @Mapping(target = "accountSecurityDetailEntity", source = "accountSecurityDetail")
    @Mapping(target = "accountPreferenceEntity", source = "accountPreference")
    @Mapping(target = "personEntity", source = "person")
    @Mapping(target = "accountNonExpired", source = "accountNonExpired")
    @Mapping(target = "accountNonLocked", source = "accountNonLocked")
    @Mapping(target = "credentialsNonExpired", source = "credentialsNonExpired")
    @Mapping(target = "enabled", source = "enabled")
    AccountEntity toEntity(Account account);

    @AfterMapping
    default void linkChildEntities(@MappingTarget AccountEntity accountEntity) {
        if (accountEntity.getPersonEntity() != null) {
            accountEntity.getPersonEntity().setAccountEntity(accountEntity);
        }
        if (accountEntity.getAccountPreferenceEntity() != null) {
            accountEntity.getAccountPreferenceEntity().setAccountEntity(accountEntity);
        }
        if (accountEntity.getAccountSecurityDetailEntity() != null) {
            accountEntity.getAccountSecurityDetailEntity().setAccountEntity(accountEntity);
        }
    }

}
