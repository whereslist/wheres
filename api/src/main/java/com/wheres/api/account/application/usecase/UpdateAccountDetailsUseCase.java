package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.UpdateAccountDetailsRequestDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.domain.repository.AuthenticationRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UpdateAccountDetailsUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final AccountRepository accountRepository;
    private final AuthenticationRepository authenticationRepository;

    public UpdateAccountDetailsUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            AccountRepository accountRepository,
            AuthenticationRepository authenticationRepository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.accountRepository = accountRepository;
        this.authenticationRepository = authenticationRepository;
    }

    @Transactional
    public void execute(UpdateAccountDetailsRequestDTO dto) {
        Account account = getCurrentAccountUseCase.execute();

        if (dto.firstName() != null) {
            account.setFirstName(dto.firstName());
        }

        if (dto.lastName() != null) {
            account.setLastName(dto.lastName());
        }

        accountRepository.save(account);
        authenticationRepository.refreshUserDetail(account.getUsername());
    }
}
