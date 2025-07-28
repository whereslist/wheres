package com.wheres.api.account.infrastructure.gateway;

import com.wheres.api.account.application.gateway.AccountGateway;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.infrastructure.mapper.AccountMapper;
import com.wheres.api.account.infrastructure.persistence.AccountEntity;
import com.wheres.api.account.infrastructure.persistence.SpringUserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implementation of AuthenticationGateway that uses Spring Security to
 * get the current session user's details.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Component
public class SpringSecurityAccountGateway implements AccountGateway {

    private final AccountMapper accountMapper;

    public SpringSecurityAccountGateway(AccountMapper accountMapper) {
        this.accountMapper = accountMapper;
    }

    @Override
    public Optional<Account> getSessionAccount() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof SpringUserDetails(
                AccountEntity accountEntity
        )) {
            var accountDomain = accountMapper.toDomain(accountEntity);
            return Optional.of(accountDomain);
        }

        return Optional.empty();
    }
}
