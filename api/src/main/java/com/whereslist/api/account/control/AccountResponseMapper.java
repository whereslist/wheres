package com.whereslist.api.account.control;

import com.whereslist.api.account.boundary.AccountResponseDTO;
import com.whereslist.api.account.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountResponseMapper {

    public AccountResponseDTO toDTO(Account account) {

        if (account == null) {
            return null;
        }

        return new AccountResponseDTO(account.getUsername(), account.getFirstName(), account.getLastName(),
                account.getAccountSecurityDetail().getCountryIDNumber(), account.getAccountSecurityDetail().getDateOfBirth(),
                account.getAccountSecurityDetail().getGender().getValue(),
                account.getAccountSecurityDetail().getNationality().getName(),
                account.isEnabled());
    }

}
