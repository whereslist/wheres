package com.whereslist.api.account.control;

import com.whereslist.api.account.boundary.AccountRequestDTO;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import com.whereslist.api.accountPreferece.entity.AccountPreference;
import com.whereslist.api.accountSecurityDetail.entity.AccountSecurityDetail;
import com.whereslist.api.alias.infrastructure.persistence.AliasEntity;
import com.whereslist.api.nationality.infrastructure.persistence.NationalityEntity;
import com.whereslist.api.person.entity.Person;
import com.whereslist.api.shared.enumerator.Gender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public final class AccountRequestMapper {

    public AccountRequestDTO toDTO(Account account) {

        if (account == null) {
            return null;
        }

        return new AccountRequestDTO(true, account.getUsername(), account.getPassword(), account.getFirstName(),
                account.getLastName(), account.getAccountSecurityDetail().getCountryIDNumber(),
                account.getAccountSecurityDetail().getDateOfBirth(), account.getAccountSecurityDetail().getGender().getValue(),
                account.getAccountSecurityDetail().getNationalityEntity().getId(), account.getAccountSecurityDetail().getPinCode(),
                account.getPerson().getAliasEntity().getAliasName());
    }

    public Account toAccount(AccountRequestDTO accountRequestDTO, AliasEntity aliasEntity, NationalityEntity nationalityEntity,
                             PasswordEncoder passwordEncoder) {
        if (accountRequestDTO == null) {
            return null;
        }

        if (!accountRequestDTO.agrees()) {
            return null;
        }

        Account account = new Account();
        AccountSecurityDetail accountSecurityDetail = new AccountSecurityDetail();
        AccountPreference accountPreference = new AccountPreference();
        Person person = new Person();

        account.setAccountSecurityDetail(accountSecurityDetail);
        account.setAccountPreference(accountPreference);
        account.setPerson(person);
        accountSecurityDetail.setAccount(account);
        accountPreference.setAccount(account);
        person.setAccount(account);

        if (accountRequestDTO.username() != null) {
            account.setUsername(accountRequestDTO.username());
        }
        if (accountRequestDTO.password() != null) {
            account.setPassword(passwordEncoder.encode(accountRequestDTO.password()));
        }
        if (accountRequestDTO.firstName() != null) {
            account.setFirstName(accountRequestDTO.firstName());
            account.getPerson().setName(accountRequestDTO.firstName());
        }
        if (accountRequestDTO.lastName() != null) {
            account.setLastName(accountRequestDTO.lastName());
        }
        if (accountRequestDTO.countryIDNumber() != null) {
            account.getAccountSecurityDetail().setCountryIDNumber(accountRequestDTO.countryIDNumber());
        }
        if (accountRequestDTO.dateOfBirth() != null) {
            account.getAccountSecurityDetail().setDateOfBirth(accountRequestDTO.dateOfBirth());
        }
        if (accountRequestDTO.gender() != null) {
            account.getAccountSecurityDetail().setGender(Gender.convertValue(accountRequestDTO.gender()));
        }
        if (accountRequestDTO.nationalityId() != null) {
            account.getAccountSecurityDetail().setNationalityEntity(nationalityEntity);
        }
        if (accountRequestDTO.pinCode() != null) {
            account.getAccountSecurityDetail().setPinCode(passwordEncoder.encode(accountRequestDTO.pinCode()));
        }
        if (accountRequestDTO.personAlias() != null) {
            account.getPerson().setAliasEntity(aliasEntity);
        }
        account.setAccountNonExpired(true);
        account.setAccountNonLocked(true);
        account.setCredentialsNonExpired(true);
        account.setEnabled(true);
        account.getRoles().add(Role.ROLE_USER);

        return account;
    }

}
