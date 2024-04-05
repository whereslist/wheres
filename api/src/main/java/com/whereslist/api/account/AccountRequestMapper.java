package com.whereslist.api.account;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.whereslist.api.accountSecurityInfo.AccountSecurityDetail;
import com.whereslist.api.shared.enumerator.Gender;
import com.whereslist.api.shared.enumerator.Role;

@Component
public final class AccountRequestMapper {

	public AccountRequestDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountRequestDTO(true, account.getUsername(), account.getPassword(), account.getName(),
				account.getSurname(), account.getGender().getValue(), account.getSecurityDetail().getCountryIDNumber(),
				account.getSecurityDetail().getDateOfBirth(), account.getSecurityDetail().getNationality(),
				account.getSecurityDetail().getPinCode());
	}

	public Account toAccount(AccountRequestDTO accountCreateRequestDTO, PasswordEncoder passwordEncoder) {
		if (accountCreateRequestDTO == null) {
			return null;
		}

		if (!accountCreateRequestDTO.agrees()) {
			return null;
		}

		Account account = new Account();
		AccountSecurityDetail accountSecurityDetail = new AccountSecurityDetail();

		account.setSecurityDetail(accountSecurityDetail);
		accountSecurityDetail.setAccount(account);

		if (accountCreateRequestDTO.username() != null) {
			account.setUsername(accountCreateRequestDTO.username());
		}
		if (accountCreateRequestDTO.password() != null) {
			account.setPassword(passwordEncoder.encode(accountCreateRequestDTO.password()));
		}
		if (accountCreateRequestDTO.name() != null) {
			account.setName(accountCreateRequestDTO.name());
		}
		if (accountCreateRequestDTO.surname() != null) {
			account.setSurname(accountCreateRequestDTO.surname());
		}
		if (accountCreateRequestDTO.gender() != null) {
			account.setGender(Gender.convertValue(accountCreateRequestDTO.gender()));
		}
		if (accountCreateRequestDTO.countryIDNumber() != null) {
			account.getSecurityDetail().setCountryIDNumber(accountCreateRequestDTO.countryIDNumber());
		}
		if (accountCreateRequestDTO.dateOfBirth() != null) {
			account.getSecurityDetail().setDateOfBirth(accountCreateRequestDTO.dateOfBirth());
		}
		if (accountCreateRequestDTO.nationality() != null) {
			account.getSecurityDetail().setNationality(accountCreateRequestDTO.nationality());
		}
		if (accountCreateRequestDTO.pinCode() != null) {
			account.getSecurityDetail().setPinCode(passwordEncoder.encode(accountCreateRequestDTO.pinCode()));
		}
		account.setAccountNonExpired(true);
		account.setAccountNonLocked(true);
		account.setCredentialsNonExpired(true);
		account.setEnabled(true);
		account.setRole(Role.ROLE_USER);

		return account;
	}

}
