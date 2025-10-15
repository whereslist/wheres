package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.UpdateAccountDetailsDTO;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateAccountDetailsUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final AccountRepository accountRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UpdateAccountDetailsUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            AccountRepository accountRepository,
            ApplicationEventPublisher eventPublisher) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.accountRepository = accountRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(UpdateAccountDetailsDTO dto) {
        var account = getCurrentAccountUseCase.execute();

        if (dto.firstName() != null) {
            account.setFirstName(dto.firstName());
        }

        if (dto.lastName() != null) {
            account.setLastName(dto.lastName());
        }

        accountRepository.save(account);
        eventPublisher.publishEvent(new AccountUpdatedEvent(account));
    }
}
