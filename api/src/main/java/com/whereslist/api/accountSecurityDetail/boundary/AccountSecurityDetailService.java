package com.whereslist.api.accountSecurityDetail.boundary;

import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;

public interface AccountSecurityDetailService {

    boolean questionsValidation(AccountSecurityDetailRequestDTO request, AccountSecurityDetailResponseDTO response);

    void updateCountryIDNumber(HttpSession session, String countryIDNumber);

    void updateDateOfBirth(HttpSession session, LocalDate dateOfBirth);

    void updateGender(HttpSession session, String gender);

    void updateNationality(HttpSession session, Long nationalityId);

    void updatePinCode(HttpSession session, String pinCode);

}
