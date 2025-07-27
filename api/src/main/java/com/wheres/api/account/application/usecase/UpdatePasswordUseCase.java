package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.PasswordRequestDTO;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UpdatePasswordUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public UpdatePasswordUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase,
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.refreshUserDetailsInAllSessionsUseCase = refreshUserDetailsInAllSessionsUseCase;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void execute(PasswordRequestDTO dto) {
        var account = getCurrentAccountUseCase.execute();
        var newEncodedPassword = passwordEncoder.encode(dto.password());
        account.setPassword(newEncodedPassword);
        accountRepository.save(account);
        refreshUserDetailsInAllSessionsUseCase.execute(account.getUsername());
    }
}
