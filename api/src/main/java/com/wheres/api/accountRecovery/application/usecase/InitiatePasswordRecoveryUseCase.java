package com.wheres.api.accountRecovery.application.usecase;


import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountRecovery.application.gateway.PasswordRecoveryGateway;
import com.wheres.api.shared.exception.RecordNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InitiatePasswordRecoveryUseCase {

    private final AccountRepository accountRepository;
    private final PasswordRecoveryGateway recoveryGateway;

    public InitiatePasswordRecoveryUseCase(AccountRepository accountRepository, PasswordRecoveryGateway recoveryGateway) {
        this.accountRepository = accountRepository;
        this.recoveryGateway = recoveryGateway;
    }

    @Transactional
    public void execute(String username) {
        if (!accountRepository.existsByUsername(username)) {
            throw new RecordNotFoundException(username);
        }
        recoveryGateway.startRecovery(username);
    }
}