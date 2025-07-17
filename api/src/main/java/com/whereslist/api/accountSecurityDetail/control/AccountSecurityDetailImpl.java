package com.whereslist.api.accountSecurityDetail.control;

import com.whereslist.api.account.boundary.AccountService;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.accountSecurityDetail.boundary.AccountSecurityDetailRequestDTO;
import com.whereslist.api.accountSecurityDetail.boundary.AccountSecurityDetailResponseDTO;
import com.whereslist.api.accountSecurityDetail.boundary.AccountSecurityDetailService;
import com.whereslist.api.accountSecurityDetail.entity.AccountSecurityDetail;
import com.whereslist.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.whereslist.api.shared.enumerator.Gender;
import com.whereslist.api.shared.exception.AccountNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;

@Service
@Validated
public class AccountSecurityDetailImpl implements AccountSecurityDetailService {

    private final AccountSecurityDetailRepository accountSecurityDetailRepository;
    private final FindNationalityByIdUseCase findNationalityByIdUseCase;
    private final AccountService accountService;
    private final PasswordEncoder passwordEncoder;

    public AccountSecurityDetailImpl(
            AccountSecurityDetailRepository accountSecurityDetailRepository,
            FindNationalityByIdUseCase findNationalityByIdUseCase,
            PasswordEncoder passwordEncoder,
            AccountService accountService) {
        this.accountSecurityDetailRepository = accountSecurityDetailRepository;
        this.findNationalityByIdUseCase = findNationalityByIdUseCase;
        this.passwordEncoder = passwordEncoder;
        this.accountService = accountService;
    }

    @Override
    public boolean questionsValidation(AccountSecurityDetailRequestDTO request,
                                       AccountSecurityDetailResponseDTO response) {

        if (!request.countryIDNumber().equals(response.countryIDNumber())) {
            return false;
        }

        if (!request.dateOfBirth().isEqual(response.dateOfBirth())) {
            return false;
        }

        return passwordEncoder.matches(request.pinCode(), response.pinCode());
    }

    @Override
    @Transactional
    public void updateCountryIDNumber(String countryIDNumber) {

        Account account = getCurrentAccount();

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setCountryIDNumber(countryIDNumber);

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(account.getUsername());
    }

    @Override
    @Transactional
    public void updateDateOfBirth(LocalDate dateOfBirth) {

        Account account = getCurrentAccount();

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setDateOfBirth(dateOfBirth);

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(account.getUsername());
    }

    @Override
    @Transactional
    public void updateGender(String gender) {

        Account account = getCurrentAccount();

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setGender(Gender.convertValue(gender));

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(account.getUsername());
    }

    @Override
    @Transactional
    public void updateNationality(Long nationalityId) {

        Account account = getCurrentAccount();

        var nationalityEntity = findNationalityByIdUseCase.execute(nationalityId);

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setNationalityEntity(nationalityEntity);

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(account.getUsername());
    }

    @Override
    @Transactional
    public void updatePinCode(String pinCode) {

        Account account = getCurrentAccount();

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setPinCode(passwordEncoder.encode(pinCode));

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(account.getUsername());
    }

    private Account getCurrentAccount() {
        return accountService.getAccount().orElseThrow(AccountNotFoundException::new);
    }

}
