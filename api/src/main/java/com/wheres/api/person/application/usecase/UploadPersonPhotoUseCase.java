package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UploadPersonPhotoUseCase {

    private final AccountRepository accountRepository;
    private final StorageGateway storageGateway;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase;

    public UploadPersonPhotoUseCase(
            AccountRepository accountRepository,
            StorageGateway storageGateway,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase) {
        this.accountRepository = accountRepository;
        this.storageGateway = storageGateway;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.refreshUserDetailsInAllSessionsUseCase = refreshUserDetailsInAllSessionsUseCase;
    }

    @Transactional
    public Person execute(FileInput fileInput) {

        if (fileInput == null || fileInput.content() == null || !fileInput.contentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        String oldPhotoPath = person.getPhotoUrl();

        if (oldPhotoPath != null && !oldPhotoPath.isBlank()) {
            storageGateway.deleteFile(oldPhotoPath);
        }

        var context = new UploadContext(account.getId().toString(), "photos");
        String newPhotoPath = storageGateway.uploadFile(fileInput, context);

        person.setPhotoUrl(newPhotoPath);
        accountRepository.save(account);

        refreshUserDetailsInAllSessionsUseCase.execute(account.getUsername());
        return person;
    }
}