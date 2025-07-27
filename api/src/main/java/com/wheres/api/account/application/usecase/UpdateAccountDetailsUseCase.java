package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.UpdateAccountDetailsRequestDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UpdateAccountDetailsUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase;
    private final AccountRepository accountRepository;

    public UpdateAccountDetailsUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase,
            AccountRepository accountRepository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.refreshUserDetailsInAllSessionsUseCase = refreshUserDetailsInAllSessionsUseCase;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public void execute(UpdateAccountDetailsRequestDTO dto) {
        var account = getCurrentAccountUseCase.execute();

        if (dto.firstName() != null) {
            account.setFirstName(dto.firstName());
        }

        if (dto.lastName() != null) {
            account.setLastName(dto.lastName());
        }

        accountRepository.save(account);
        refreshUserDetailsInAllSessionsUseCase.execute(account.getUsername());
    }
}
