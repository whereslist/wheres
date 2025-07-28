package com.wheres.api.authentication.application.usecase;

import com.wheres.api.account.application.dto.PasswordRequestDTO;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.application.gateway.PasswordRecoveryGateway;
import com.wheres.api.shared.exception.AccessForbiddenException;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ResetPasswordAfterRecoveryUseCase {

    private final PasswordRecoveryGateway recoveryGateway;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public ResetPasswordAfterRecoveryUseCase(
            PasswordRecoveryGateway recoveryGateway,
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder) {
        this.recoveryGateway = recoveryGateway;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Executes the password reset.
     *
     * @param passwordDTO The DTO containing the new password.
     * @throws AccessForbiddenException if the flow is not at the correct step.
     */
    @Transactional
    public void execute(PasswordRequestDTO passwordDTO) {
        recoveryGateway.validateStep("AWAITING_PASSWORD_RESET");
        String username = recoveryGateway.getRecoveryUsername();
        var account = accountRepository.findByUsername(username)
                .orElseThrow(AccessForbiddenException::new);
        String newEncodedPassword = passwordEncoder.encode(passwordDTO.password());
        account.setPassword(newEncodedPassword);
        accountRepository.save(account);
        recoveryGateway.clearRecoverySession();
    }
}
