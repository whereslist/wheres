package com.wheres.api.accountSecurityDetail.infrastructure.presenter;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailDTO;
import com.wheres.api.nationality.application.dto.NationalityDTO;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class AccountSecurityDetailPresenter {

    public AccountSecurityDetailDTO toDTO(Account account) {
        if (account == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        var nationalityDTO = new NationalityDTO(
                account.getNationalityId(),
                account.getNationalityName(currentUserLocale)
        );
        return new AccountSecurityDetailDTO(
                account.getDateOfBirth(),
                account.getGender(),
                nationalityDTO
        );
    }

}
