package com.wheres.api.account.infrastructure.presenter;

import com.wheres.api.account.application.dto.AccountResponseDTO;
import com.wheres.api.account.application.dto.UserResponseDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AccountPresenter {

    @Value("${file.upload.base-url}")
    private String baseUrl;

    public AccountResponseDTO toAccountDTO(Account account) {
        if (account == null) {
            return null;
        }
        var person = account.getPerson();
        String photoUrl = person != null && person.getPhotoUrl() != null ? baseUrl + person.getPhotoUrl() : null;
        return new AccountResponseDTO(
                account.getUsername(),
                account.getFirstName(),
                account.getLastName(),
                account.getAccountSecurityDetail().getCountryIDNumber(),
                account.getAccountSecurityDetail().getDateOfBirth(),
                account.getAccountSecurityDetail().getGender().getValue(),
                photoUrl,
                account.isEnabled()
        );
    }

    public UserResponseDTO toUserDTO(Account account) {
        if (account == null) {
            return null;
        }
        var person = account.getPerson();
        var name = person != null ? person.getName() : null;
        var photoUrl = person != null && person.getPhotoUrl() != null ? baseUrl + person.getPhotoUrl() : null;
        var aliasName = person != null && person.getAlias() != null ? person.getAlias().getAliasName() : null;
        Set<String> roleNames = account.getRoles().stream().map(Role::getValue).collect(Collectors.toSet());
        return new UserResponseDTO(
                name,
                photoUrl,
                aliasName,
                roleNames,
                account.getAccountPreference()
        );
    }
}
