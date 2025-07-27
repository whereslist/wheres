package com.wheres.api.accountSecurityDetail.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountSecurityDetail.application.dto.UpdateAccountSecurityDetailsDTO;
import com.wheres.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.wheres.api.shared.enumerator.Gender;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UpdateAccountSecurityDetailsUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final AccountRepository accountRepository;
    private final FindNationalityByIdUseCase findNationalityByIdUseCase;
    private final PasswordEncoder passwordEncoder;

    public UpdateAccountSecurityDetailsUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            AccountRepository accountRepository,
            FindNationalityByIdUseCase findNationalityByIdUseCase,
            PasswordEncoder passwordEncoder) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.accountRepository = accountRepository;
        this.findNationalityByIdUseCase = findNationalityByIdUseCase;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void execute(UpdateAccountSecurityDetailsDTO dto) {
        Account account = getCurrentAccountUseCase.execute();
        var securityDetails = account.getAccountSecurityDetail();

        if (dto.countryIDNumber() != null) {
            securityDetails.setCountryIDNumber(dto.countryIDNumber());
        }
        if (dto.dateOfBirth() != null) {
            securityDetails.setDateOfBirth(dto.dateOfBirth());
        }
        if (dto.gender() != null) {
            securityDetails.setGender(Gender.convertValue(dto.gender()));
        }
        if (dto.nationalityId() != null) {
            var nationality = findNationalityByIdUseCase.execute(dto.nationalityId());
            securityDetails.setNationality(nationality);
        }
        if (dto.pinCode() != null) {
            securityDetails.setPinCode(passwordEncoder.encode(dto.pinCode()));
        }

        accountRepository.save(account);
    }
}