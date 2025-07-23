package com.wheres.api.account.application.usecase;

import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UpdateUsernameUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase;
    private final AccountRepository accountRepository;

    public UpdateUsernameUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase,
            AccountRepository accountRepository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.refreshUserDetailsInAllSessionsUseCase = refreshUserDetailsInAllSessionsUseCase;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public void execute(String newUsername) {
        if (accountRepository.existsByUsername(newUsername)) {
            throw new ElementAlreadyPresentException(newUsername);
        }

        var account = getCurrentAccountUseCase.execute();
        account.setUsername(newUsername);
        accountRepository.save(account);
        refreshUserDetailsInAllSessionsUseCase.execute(account.getUsername());
    }
}