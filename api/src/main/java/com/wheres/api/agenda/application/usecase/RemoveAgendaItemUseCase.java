package com.wheres.api.agenda.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.agenda.domain.entity.AgendaItem;
import com.wheres.api.agenda.domain.repository.AgendaItemRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RemoveAgendaItemUseCase {

    private final AgendaItemRepository agendaItemRepository;
    private final AccountGateway accountGateway;

    public RemoveAgendaItemUseCase(AgendaItemRepository agendaItemRepository, AccountGateway accountGateway) {
        this.agendaItemRepository = agendaItemRepository;
        this.accountGateway = accountGateway;
    }

    public void execute(UUID itemId) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        AgendaItem item = agendaItemRepository.findById(itemId)
                .orElseThrow(() -> new RecordNotFoundException(itemId.toString()));

        if (!item.getAccountId().equals(accountId)) {
            throw new AccessDeniedException("You are not the owner of this agenda item");
        }

        agendaItemRepository.delete(item);
    }
}
