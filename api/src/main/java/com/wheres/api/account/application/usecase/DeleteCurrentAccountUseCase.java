package com.wheres.api.account.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class DeleteCurrentAccountUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final AccountRepository accountRepository;

    public DeleteCurrentAccountUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            AccountRepository accountRepository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public void execute() {
        Account account = getCurrentAccountUseCase.execute();
        accountRepository.deleteById(account.getId());
        // A lógica de logout (limpar SecurityContext, invalidar tokens)
        // pode ser acionada aqui por um serviço ou por um listener de eventos.
    }
}