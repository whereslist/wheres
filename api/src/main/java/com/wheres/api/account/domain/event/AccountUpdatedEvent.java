package com.wheres.api.account.domain.event;

import com.wheres.api.account.domain.entity.Account;

public record AccountUpdatedEvent(Account account) {
}
