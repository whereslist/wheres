package com.whereslist.api.accountSecurityDetail.control;

import com.whereslist.api.account.boundary.AccountService;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.accountSecurityDetail.boundary.AccountSecurityDetailRequestDTO;
import com.whereslist.api.accountSecurityDetail.boundary.AccountSecurityDetailResponseDTO;
import com.whereslist.api.accountSecurityDetail.boundary.AccountSecurityDetailService;
import com.whereslist.api.accountSecurityDetail.entity.AccountSecurityDetail;
import com.whereslist.api.nationality.boundary.NationalityService;
import com.whereslist.api.nationality.entity.Nationality;
import com.whereslist.api.shared.enumerator.Gender;
import com.whereslist.api.shared.exception.AccountNotFoundException;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;

@Service
@Validated
public class AccountSecurityDetailImpl implements AccountSecurityDetailService {

    private final AccountSecurityDetailRepository accountSecurityDetailRepository;
    private final NationalityService nationalityService;
    private final AccountService accountService;
    private final PasswordEncoder passwordEncoder;

    public AccountSecurityDetailImpl(
            AccountSecurityDetailRepository accountSecurityDetailRepository,
            NationalityService nationalityService,
            PasswordEncoder passwordEncoder,
            AccountService accountService) {
        this.accountSecurityDetailRepository = accountSecurityDetailRepository;
        this.nationalityService = nationalityService;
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
    public void updateCountryIDNumber(HttpSession session, String countryIDNumber) {

        Account account = getCurrentAccount();

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setCountryIDNumber(countryIDNumber);

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(session, account.getUsername());
    }

    @Override
    @Transactional
    public void updateDateOfBirth(HttpSession session, LocalDate dateOfBirth) {

        Account account = getCurrentAccount();

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setDateOfBirth(dateOfBirth);

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(session, account.getUsername());
    }

    @Override
    @Transactional
    public void updateGender(HttpSession session, String gender) {

        Account account = getCurrentAccount();

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setGender(Gender.convertValue(gender));

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(session, account.getUsername());
    }

    @Override
    @Transactional
    public void updateNationality(HttpSession session, Long nationalityId) {

        Account account = getCurrentAccount();

        Nationality nationality = nationalityService.findById(nationalityId);

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setNationality(nationality);

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(session, account.getUsername());
    }

    @Override
    @Transactional
    public void updatePinCode(HttpSession session, String pinCode) {

        Account account = getCurrentAccount();

        AccountSecurityDetail accountSecurityDetail = account.getAccountSecurityDetail();
        accountSecurityDetail.setPinCode(passwordEncoder.encode(pinCode));

        accountSecurityDetailRepository.save(accountSecurityDetail);
        accountService.refreshUserDetail(session, account.getUsername());
    }

    private Account getCurrentAccount() {
        return accountService.getAccount().orElseThrow(AccountNotFoundException::new);
    }

}
