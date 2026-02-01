package com.wheres.api.event.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use case for canceling participation in an event.
 */
@Service
public class CancelEventParticipationUseCase {

    private final EventRepository eventRepository;
    private final AccountGateway accountGateway;

    public CancelEventParticipationUseCase(
            EventRepository eventRepository,
            AccountGateway accountGateway) {
        this.eventRepository = eventRepository;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public boolean execute(String aliasName) {
        Event event = eventRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        UUID accountId = accountGateway.getSessionAccount()
                .map(Account::getId)
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"));

        if (event.isPastEvent()) {
            throw new IllegalStateException("Cannot cancel participation in a past event");
        }

        boolean removed = event.removeParticipant(accountId);
        if (removed) {
            eventRepository.save(event);
        }
        return removed;
    }
}
