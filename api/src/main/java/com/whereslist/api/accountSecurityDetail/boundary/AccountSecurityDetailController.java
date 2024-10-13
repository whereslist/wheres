package com.whereslist.api.accountSecurityDetail.boundary;

import com.whereslist.api.accountSecurityDetail.control.AccountSecurityDetailResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.nationality.NationalityRequestDTO;
import com.whereslist.api.shared.exception.AccessForbiddenException;
import com.whereslist.api.shared.exception.ArgumentNullException;
import com.whereslist.api.shared.exception.RecordNotFoundException;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api")
public class AccountSecurityDetailController {

    private static final String SECURITY_DETAIL = "ACCOUNT_SECURITY_DETAIL";

    private final AccountSecurityDetailService accountSecurityDetailService;

    public AccountSecurityDetailController(AccountSecurityDetailService accountSecurityDetailService,
                                           AccountSecurityDetailResponseMapper accountSecurityDetailResponseMapper) {
        this.accountSecurityDetailService = accountSecurityDetailService;
    }

    @PostMapping("/public/account-security-details/questions-validation")
    public String questionsValidation(@RequestBody @Valid AccountSecurityDetailRequestDTO accountSecurityDetailRequestDTO,
                                      HttpSession session) {

        AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) session
                .getAttribute(SECURITY_DETAIL);

        if (accountSecurityDetailResponseDTO == null) {
            throw new ArgumentNullException("Response");
        }

        if (!accountSecurityDetailService.questionsValidation(accountSecurityDetailRequestDTO,
                accountSecurityDetailResponseDTO)) {
            session.removeAttribute(SECURITY_DETAIL);
            throw new AccessForbiddenException();
        }

        session.setAttribute(SECURITY_DETAIL, accountSecurityDetailResponseDTO);
        return "redirect:/api/public/accounts/change-password";
    }

    @PatchMapping("/auth/account-security-details/patch-country-id-number")
    public ResponseEntity<Void> patchCountryIDNumber(@RequestBody CountryIDNumberDTO countryIDnumberDTO) {
        try {
            accountSecurityDetailService.updateCountryIDNumber(countryIDnumberDTO.countryIDNumber());
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/auth/account-security-details/patch-date-of-birth")
    public ResponseEntity<Void> patchDateOfBirth(@RequestBody DateOfBirthRequestDTO dateOfBirthRequestDTO) {
        try {
            accountSecurityDetailService.updateDateOfBirth(dateOfBirthRequestDTO.dateOfBirth());
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/auth/account-security-details/patch-gender")
    public ResponseEntity<Void> patchGender(@RequestBody GenderRequestDTO genderRequestDTO) {
        try {
            accountSecurityDetailService.updateGender(genderRequestDTO.gender());
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/auth/account-security-details/patch-nationality")
    public ResponseEntity<Void> patchNationality(@RequestBody NationalityRequestDTO nationalityRequestDTO) {
        try {
            Long nationalityId = Long.parseLong(nationalityRequestDTO.nationalityId());
            accountSecurityDetailService.updateNationality(nationalityId);
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/auth/account-security-details/patch-pin-code")
    public ResponseEntity<Void> patchPinCode(@RequestBody @Valid PinCodeRequestDTO pinCodeRequestDTO) {
        try {
            accountSecurityDetailService.updatePinCode(pinCodeRequestDTO.pinCode());
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

}
