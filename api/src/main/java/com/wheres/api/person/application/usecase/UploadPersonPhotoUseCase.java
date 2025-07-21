package com.wheres.api.person.application.usecase;

import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.upload.StorageService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UploadPersonPhotoUseCase {

    private final PersonRepository personRepository;
    private final AccountRepository accountRepository;
    private final StorageService storageService;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;

    public UploadPersonPhotoUseCase(
            PersonRepository personRepository,
            AccountRepository accountRepository,
            StorageService storageService,
            GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.personRepository = personRepository;
        this.accountRepository = accountRepository;
        this.storageService = storageService;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
    }

    @Transactional
    public String execute(MultipartFile file) {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        if (storageService.isInvalidFile(file)) {
            if (person.getPhotoUrl() != null && !person.getPhotoUrl().isBlank()) {
                storageService.deleteFile(person.getPhotoUrl());
            }
            person.setPhotoUrl(null);
            personRepository.save(person);
            accountRepository.refreshUserDetail(account.getUsername());
        }

        var fileName = storageService.uploadFile(file);
        person.setPhotoUrl(fileName);
        personRepository.save(person);

        accountRepository.refreshUserDetail(account.getUsername());
        return storageService.load(fileName);
    }
}