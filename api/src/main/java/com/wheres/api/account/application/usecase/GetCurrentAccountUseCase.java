package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.gateway.AccountGateway;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.shared.exception.AccountNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GetCurrentAccountUseCase {

    private final AccountGateway accountGateway;

    public GetCurrentAccountUseCase(AccountGateway accountGateway) {
        this.accountGateway = accountGateway;
    }

    public Account execute() {
        return accountGateway.getSessionAccount()
                .orElseThrow(AccountNotFoundException::new);
    }
}
