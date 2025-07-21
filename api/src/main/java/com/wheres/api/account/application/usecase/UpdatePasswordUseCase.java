package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.PasswordRequestDTO;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.domain.repository.AuthenticationRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UpdatePasswordUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationRepository authenticationRepository;

    public UpdatePasswordUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationRepository authenticationRepository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationRepository = authenticationRepository;
    }

    @Transactional
    public void execute(PasswordRequestDTO dto) {
        var account = getCurrentAccountUseCase.execute();
        var newEncodedPassword = passwordEncoder.encode(dto.password());
        account.setPassword(newEncodedPassword);
        accountRepository.save(account);
        authenticationRepository.refreshUserDetail(account.getUsername());
    }
}
