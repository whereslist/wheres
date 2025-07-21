package com.wheres.api.accountSecurityDetail.infrastructure.presenter;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailResponseDTO;
import org.springframework.stereotype.Component;

@Component
public final class AccountSecurityDetailPresenter {

    public AccountSecurityDetailResponseDTO toDTO(Account account) {
        if (account == null) {
            return null;
        }
        return new AccountSecurityDetailResponseDTO(
                account.getUsername(),
                account.getAccountSecurityDetail().getCountryIDNumber(),
                account.getAccountSecurityDetail().getDateOfBirth(),
                account.getAccountSecurityDetail().getPinCode()
        );
    }

}
