package com.wheres.api.account.application.usecase;

import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.domain.repository.AuthenticationRepository;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UpdateUsernameUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final AccountRepository accountRepository;
    private final AuthenticationRepository authenticationRepository;

    public UpdateUsernameUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            AccountRepository accountRepository,
            AuthenticationRepository authenticationRepository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.accountRepository = accountRepository;
        this.authenticationRepository = authenticationRepository;
    }

    @Transactional
    public void execute(String newUsername) {
        if (accountRepository.existsByUsername(newUsername)) {
            throw new ElementAlreadyPresentException(newUsername);
        }

        var account = getCurrentAccountUseCase.execute();
        account.setUsername(newUsername);
        accountRepository.save(account);
        authenticationRepository.refreshUserDetail(account.getUsername());
    }
}