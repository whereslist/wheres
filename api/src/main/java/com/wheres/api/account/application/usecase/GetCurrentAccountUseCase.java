package com.wheres.api.account.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.infrastructure.persistence.SpringUserDetails;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.account.infrastructure.mapper.AccountMapper;
import com.wheres.api.shared.exception.AccountNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetCurrentAccountUseCase {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    public GetCurrentAccountUseCase(AccountRepository accountRepository,
                                    AccountMapper accountMapper) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
    }

    @Transactional
    public Account execute() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof SpringUserDetails) {
            return Optional.of(((SpringUserDetails) authentication.getPrincipal()).accountEntity())
                    .map(accountMapper::toDomain)
                    .orElseThrow(AccountNotFoundException::new);
        }
        return null;
    }
}
