package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.alias.application.usecase.ValidateAliasUniquenessUseCase;
import com.wheres.api.person.application.dto.UpdatePersonDetailsRequestDTO;
import com.wheres.api.person.domain.event.PersonSavedEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdatePersonDetailsUseCase {

    private final AccountRepository accountRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public UpdatePersonDetailsUseCase(AccountRepository accountRepository,
                                      GetCurrentAccountUseCase getCurrentAccountUseCase,
                                      ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase,
                                      ApplicationEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.validateAliasUniquenessUseCase = validateAliasUniquenessUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(UpdatePersonDetailsRequestDTO dto) {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();

        if (dto.name() != null) {
            person.setName(dto.name());
        }

        if (dto.description() != null) {
            person.setDescription(dto.description());
        }

        if (dto.aliasName() != null && !dto.aliasName().equals(person.getAlias().getAliasName())) {
            validateAliasUniquenessUseCase.execute(dto.aliasName());
            person.setAliasName(dto.aliasName());
        }

        var savedAccount = accountRepository.save(account);
        var savedPerson = savedAccount.getPerson();
        eventPublisher.publishEvent(new PersonSavedEvent(savedPerson.getId()));
        eventPublisher.publishEvent(new AccountUpdatedEvent(savedAccount));
    }

}
