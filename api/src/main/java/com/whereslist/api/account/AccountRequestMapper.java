package com.whereslist.api.account;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.whereslist.api.accountSecurityDetail.AccountSecurityDetail;
import com.whereslist.api.nationality.Nationality;
import com.whereslist.api.person.Person;
import com.whereslist.api.shared.enumerator.Gender;
import com.whereslist.api.shared.enumerator.Role;
import com.whereslist.api.shared.model.Alias;

@Component
public final class AccountRequestMapper {

	public AccountRequestDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountRequestDTO(true, account.getUsername(), account.getPassword(), account.getFirstName(),
				account.getLastName(), account.getSecurityDetail().getCountryIDNumber(),
				account.getSecurityDetail().getDateOfBirth(), account.getSecurityDetail().getGender().getValue(),
				account.getSecurityDetail().getNationality().getId(), account.getSecurityDetail().getPinCode(),
				account.getPerson().getName(), account.getPerson().getAlias().getAliasName());
	}

	public Account toAccount(AccountRequestDTO accountRequestDTO, Nationality nationality,
			PasswordEncoder passwordEncoder) {
		if (accountRequestDTO == null) {
			return null;
		}

		if (!accountRequestDTO.agrees()) {
			return null;
		}

		Account account = new Account();
		AccountSecurityDetail accountSecurityDetail = new AccountSecurityDetail();
		Person person = new Person();

		account.setSecurityDetail(accountSecurityDetail);
		account.setPerson(person);
		accountSecurityDetail.setAccount(account);
		person.setAccount(account);

		if (accountRequestDTO.username() != null) {
			account.setUsername(accountRequestDTO.username());
		}
		if (accountRequestDTO.password() != null) {
			account.setPassword(passwordEncoder.encode(accountRequestDTO.password()));
		}
		if (accountRequestDTO.firstName() != null) {
			account.setFirstName(accountRequestDTO.firstName());
		}
		if (accountRequestDTO.lastName() != null) {
			account.setLastName(accountRequestDTO.lastName());
		}
		if (accountRequestDTO.countryIDNumber() != null) {
			account.getSecurityDetail().setCountryIDNumber(accountRequestDTO.countryIDNumber());
		}
		if (accountRequestDTO.dateOfBirth() != null) {
			account.getSecurityDetail().setDateOfBirth(accountRequestDTO.dateOfBirth());
		}
		if (accountRequestDTO.gender() != null) {
			account.getSecurityDetail().setGender(Gender.convertValue(accountRequestDTO.gender()));
		}
		if (accountRequestDTO.nationalityId() != null) {
			account.getSecurityDetail().setNationality(nationality);
		}
		if (accountRequestDTO.pinCode() != null) {
			account.getSecurityDetail().setPinCode(passwordEncoder.encode(accountRequestDTO.pinCode()));
		}
		if (accountRequestDTO.personName() != null) {
			account.getPerson().setName(accountRequestDTO.personName());
		}
		if (accountRequestDTO.personAlias() != null) {
			Alias alias = new Alias();
			alias.setAliasName(accountRequestDTO.personAlias());
			account.getPerson().setAlias(alias);
		}
		account.setAccountNonExpired(true);
		account.setAccountNonLocked(true);
		account.setCredentialsNonExpired(true);
		account.setEnabled(true);
		account.setRole(Role.ROLE_USER);

		return account;
	}

}
