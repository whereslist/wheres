package com.wheres.api.account.application.gateway;

import com.wheres.api.account.domain.entity.Account;

import java.util.Optional;

/**
 * Gateway to abstract access to user authentication information.
 * Defines a contract to get the domain entity of the currently authenticated user,
 * decoupling the application layer from security framework details.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public interface AccountGateway {

    /**
     * Retrieves the domain entity (Account) of the currently authenticated user.
     * The implementation should collect this information from the security context
     * without requiring a new database query.
     *
     * @return an Optional containing the Account entity if the user is authenticated,
     * or an empty Optional otherwise.
     */
    Optional<Account> getSessionAccount();
}