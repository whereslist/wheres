package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class DeletePersonPhotoUseCase {

    private final AccountRepository accountRepository;
    private final StorageGateway storageGateway;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsUseCase;

    public DeletePersonPhotoUseCase(AccountRepository accountRepository,
                                    StorageGateway storageGateway,
                                    GetCurrentAccountUseCase getCurrentAccountUseCase,
                                    RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsUseCase) {
        this.accountRepository = accountRepository;
        this.storageGateway = storageGateway;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.refreshUserDetailsUseCase = refreshUserDetailsUseCase;
    }

    @Transactional
    public void execute() {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        String photoPath = person.getPhotoUrl();

        if (photoPath != null && !photoPath.isBlank()) {
            storageGateway.deleteFile(photoPath);
            person.setPhotoUrl(null);
            accountRepository.save(account);
            refreshUserDetailsUseCase.execute(account.getUsername());
        }
    }
}
