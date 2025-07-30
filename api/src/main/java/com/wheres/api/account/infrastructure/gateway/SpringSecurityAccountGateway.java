package com.wheres.api.account.infrastructure.gateway;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.account.domain.model.CustomUserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implementation of AccountGateway that uses Spring Security to
 * get the current session user's details.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Component
public class SpringSecurityAccountGateway implements AccountGateway {

    @Override
    public Optional<Account> getSessionAccount() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails(
                Account account
        )) {
            return Optional.of(account);
        }

        return Optional.empty();
    }
}
