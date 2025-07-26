package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import com.wheres.api.upload.StorageService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UploadPersonPhotoUseCase {

    private final AccountRepository accountRepository;
    private final StorageService storageService;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase;

    public UploadPersonPhotoUseCase(
            AccountRepository accountRepository,
            StorageService storageService,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase) {
        this.accountRepository = accountRepository;
        this.storageService = storageService;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.refreshUserDetailsInAllSessionsUseCase = refreshUserDetailsInAllSessionsUseCase;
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
            accountRepository.save(account);
            refreshUserDetailsInAllSessionsUseCase.execute(account.getUsername());
        }

        var fileName = storageService.uploadFile(file);
        person.setPhotoUrl(fileName);
        accountRepository.save(account);
        refreshUserDetailsInAllSessionsUseCase.execute(account.getUsername());
        return storageService.load(fileName);
    }
}