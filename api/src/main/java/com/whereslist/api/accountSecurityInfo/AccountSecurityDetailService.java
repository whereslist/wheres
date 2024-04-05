package com.whereslist.api.accountSecurityInfo;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AccountSecurityDetailService {
	private final PasswordEncoder passwordEncoder;

	public AccountSecurityDetailService(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}

	public boolean questionsValidation(AccountSecurityDetailRequestDTO request,
			AccountSecurityDetailResponseDTO response) {

		if (!request.countryIDNumber().equals(response.countryIDNumber())) {
			return false;
		}

		if (!request.dateOfBirth().isEqual(response.dateOfBirth())) {
			return false;
		}

		if (!passwordEncoder.matches(request.pinCode(), response.pinCode())) {
			return false;
		}

		return true;
	}

}
