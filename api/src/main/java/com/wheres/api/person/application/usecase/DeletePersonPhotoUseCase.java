package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.person.domain.event.PersonSavedEvent;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeletePersonPhotoUseCase {

    private final AccountRepository accountRepository;
    private final StorageGateway storageGateway;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public DeletePersonPhotoUseCase(AccountRepository accountRepository,
                                    StorageGateway storageGateway,
                                    GetCurrentAccountUseCase getCurrentAccountUseCase,
                                    ApplicationEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.storageGateway = storageGateway;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute() {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        String photoPath = person.getPhotoUrl();

        if (photoPath != null && !photoPath.isBlank()) {
            storageGateway.deleteFile(photoPath);
            person.setPhotoUrl(null);
            var savedAccount = accountRepository.save(account);
            var savedPerson = savedAccount.getPerson();
            eventPublisher.publishEvent(new PersonSavedEvent(savedPerson.getId()));
            eventPublisher.publishEvent(new AccountUpdatedEvent(account));
        }
    }
}
