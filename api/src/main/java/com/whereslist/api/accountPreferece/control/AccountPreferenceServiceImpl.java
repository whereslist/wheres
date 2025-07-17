package com.whereslist.api.accountPreferece.control;

import com.whereslist.api.account.boundary.AccountService;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.accountPreferece.boundary.AccountPreferenceService;
import com.whereslist.api.accountPreferece.entity.AccountPreference;
import com.whereslist.api.language.entity.LanguageEntity;
import com.whereslist.api.shared.exception.AccountNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class AccountPreferenceServiceImpl implements AccountPreferenceService {

    private final AccountPreferenceRepository accountPreferenceRepository;
    private final AccountService accountService;

    public AccountPreferenceServiceImpl(AccountPreferenceRepository accountPreferenceRepository,
                                        AccountService accountService) {
        this.accountPreferenceRepository = accountPreferenceRepository;
        this.accountService = accountService;
    }

    @Override
    public void updateLanguage(LanguageEntity languageEntity) {
        Account account = getCurrentAccount();
        AccountPreference accountPreference = account.getAccountPreference();

        accountPreference.setLanguageEntity(languageEntity);
        accountPreferenceRepository.save(accountPreference);
        accountService.refreshUserDetail(account.getUsername());
    }

    private Account getCurrentAccount() {
        return accountService.getAccount().orElseThrow(AccountNotFoundException::new);
    }
}
