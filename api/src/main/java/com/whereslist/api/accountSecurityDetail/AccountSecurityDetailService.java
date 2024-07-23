package com.whereslist.api.accountSecurityDetail;

import java.time.LocalDate;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.whereslist.api.account.Account;
import com.whereslist.api.account.AccountService;
import com.whereslist.api.nationality.Nationality;
import com.whereslist.api.nationality.NationalityService;
import com.whereslist.api.shared.enumerator.Gender;
import com.whereslist.api.shared.exception.RecordNotFoundException;

import jakarta.transaction.Transactional;

@Service
public class AccountSecurityDetailService {
    private final AccountSecurityDetailRepository accountSecurityDetailRepository;
    private final NationalityService nationalityService;
    private final AccountService accountService;
    private final PasswordEncoder passwordEncoder;

    public AccountSecurityDetailService(AccountSecurityDetailRepository accountSecurityDetailRepository,
                                        NationalityService nationalityService, PasswordEncoder passwordEncoder, AccountService accountService) {
        this.accountSecurityDetailRepository = accountSecurityDetailRepository;
        this.nationalityService = nationalityService;
        this.passwordEncoder = passwordEncoder;
        this.accountService = accountService;
    }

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

    @Transactional
    public AccountSecurityDetail updateCountryIDNumber(String countryIDNumber) {

        Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setCountryIDNumber(countryIDNumber);

        return accountSecurityDetailRepository.save(accountSecurityDetail);
    }

    @Transactional
    public AccountSecurityDetail updateDateOfBirth(LocalDate dateOfBirth) {

        Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setDateOfBirth(dateOfBirth);

        return accountSecurityDetailRepository.save(accountSecurityDetail);
    }

    @Transactional
    public AccountSecurityDetail updateGender(String gender) {

        Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setGender(Gender.convertValue(gender));

        return accountSecurityDetailRepository.save(accountSecurityDetail);
    }

    @Transactional
    public AccountSecurityDetail updateNationality(Long nationalityId) {

        Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
        Nationality nationality = nationalityService.findById(nationalityId);

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setNationality(nationality);

        return accountSecurityDetailRepository.save(accountSecurityDetail);
    }

    @Transactional
    public AccountSecurityDetail updatePinCode(String pinCode) {

        Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setPinCode(passwordEncoder.encode(pinCode));

        return accountSecurityDetailRepository.save(accountSecurityDetail);
    }

}
