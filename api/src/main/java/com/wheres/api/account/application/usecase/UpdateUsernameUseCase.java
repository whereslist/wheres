package com.wheres.api.account.application.usecase;

import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateUsernameUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final AccountRepository accountRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UpdateUsernameUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            AccountRepository accountRepository, ApplicationEventPublisher eventPublisher) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.accountRepository = accountRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(String newUsername) {
        if (accountRepository.existsByUsername(newUsername)) {
            throw new ElementAlreadyPresentException(newUsername);
        }

        var account = getCurrentAccountUseCase.execute();
        account.setUsername(newUsername);
        accountRepository.save(account);
        eventPublisher.publishEvent(new AccountUpdatedEvent(account));
    }
}