package com.wheres.api.account.domain.event;

import com.wheres.api.account.domain.entity.Account;

/**
 * Domain event to be published whenever an Account is
 * successfully deleted.
 *
 * @param account The domain entity that was deleted.
 */
public record AccountDeletedEvent(Account account) {
}
