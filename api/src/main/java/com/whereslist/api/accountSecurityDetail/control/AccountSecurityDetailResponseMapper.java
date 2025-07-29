package com.whereslist.api.accountSecurityDetail.control;

import com.whereslist.api.accountSecurityDetail.boundary.AccountSecurityDetailResponseDTO;
import org.springframework.stereotype.Component;

import com.whereslist.api.account.entity.Account;

@Component
public final class AccountSecurityDetailResponseMapper {

    public AccountSecurityDetailResponseDTO toDTO(Account account) {

        if (account == null) {
            return null;
        }

        return new AccountSecurityDetailResponseDTO(account.getUsername(),
                account.getAccountSecurityDetail().getCountryIDNumber(), account.getAccountSecurityDetail().getDateOfBirth(),
                account.getAccountSecurityDetail().getPinCode());
    }

}
