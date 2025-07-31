package com.wheres.api.account.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.person.domain.event.PersonSavedEvent;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class DeleteAccountUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final AccountRepository accountRepository;
    private final ApplicationEventPublisher eventPublisher;


    public DeleteAccountUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            AccountRepository accountRepository,
            ApplicationEventPublisher eventPublisher) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.accountRepository = accountRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute() {
        Account account = getCurrentAccountUseCase.execute();
        accountRepository.deleteById(account.getId());
        // A lógica de logout (limpar SecurityContext, invalidar tokens)
        // pode ser acionada aqui por um serviço ou por um listener de eventos.
    }
}