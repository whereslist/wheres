package com.whereslist.api.accountSecurityDetail.boundary;

import java.time.LocalDate;

public interface AccountSecurityDetailService {

    boolean questionsValidation(AccountSecurityDetailRequestDTO request, AccountSecurityDetailResponseDTO response);

    void updateCountryIDNumber(String countryIDNumber);

    void updateDateOfBirth(LocalDate dateOfBirth);

    void updateGender(String gender);

    void updateNationality(Long nationalityId);

    void updatePinCode(String pinCode);

}
