package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.PasswordRequestDTO;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UpdatePasswordUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    public UpdatePasswordUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            ApplicationEventPublisher eventPublisher) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(PasswordRequestDTO dto) {
        var account = getCurrentAccountUseCase.execute();
        var newEncodedPassword = passwordEncoder.encode(dto.password());
        account.setPassword(newEncodedPassword);
        accountRepository.save(account);
        eventPublisher.publishEvent(new AccountUpdatedEvent(account));
    }
}
