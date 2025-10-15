package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.event.PersonSavedEvent;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UploadPersonPhotoUseCase {

    private final AccountRepository accountRepository;
    private final StorageGateway storageGateway;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public UploadPersonPhotoUseCase(
            AccountRepository accountRepository,
            StorageGateway storageGateway,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            ApplicationEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.storageGateway = storageGateway;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Person execute(FileInput fileInput) {

        if (fileInput == null || fileInput.content() == null || !fileInput.contentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        String oldPhotoPath = person.getPhotoUrl();

        // If a photo already exists, delete the old one before uploading the new one
        if (oldPhotoPath != null && !oldPhotoPath.isBlank()) {
            storageGateway.deleteFile(oldPhotoPath);
        }

        var context = new UploadContext("persons", person.getId().toString(), "profile-photos");
        String newPhotoPath = storageGateway.uploadFile(fileInput, context);

        person.setPhotoUrl(newPhotoPath);
        var savedAccount = accountRepository.save(account);

        var savedPerson = savedAccount.getPerson();
        eventPublisher.publishEvent(new PersonSavedEvent(savedPerson.getId()));
        eventPublisher.publishEvent(new AccountUpdatedEvent(savedAccount));

        return savedPerson;
    }
}