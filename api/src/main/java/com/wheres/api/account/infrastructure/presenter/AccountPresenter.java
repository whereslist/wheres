package com.wheres.api.account.infrastructure.presenter;

import com.wheres.api.account.application.dto.AccountResponseDTO;
import com.wheres.api.account.application.dto.UserResponseDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.accountPreferece.application.dto.AccountPreferenceDTO;
import com.wheres.api.language.application.dto.LanguageDTO;
import com.wheres.api.nationality.application.dto.NationalityDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AccountPresenter {

    private final StorageGateway storageGateway;

    public AccountPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public AccountResponseDTO toAccountDTO(Account account) {
        if (account == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        NationalityDTO nationalityDTO = new NationalityDTO(account.getNationalityId(), account.getNationalityName(currentUserLocale));

        return new AccountResponseDTO(
                account.getUsername(),
                account.getFirstName(),
                account.getLastName(),
                account.getAccountSecurityDetail().getCountryIDNumber(),
                account.getAccountSecurityDetail().getDateOfBirth(),
                account.getAccountSecurityDetail().getGender().getValue(),
                nationalityDTO,
                account.isEnabled()
        );
    }

    public UserResponseDTO toUserDTO(Account account) {
        if (account == null) {
            return null;
        }
        var person = account.getPerson();
        var name = person != null ? person.getName() : null;

        var photoUrl = person != null && person.getPhotoUrl() != null
                ? generateSecurePhotoUrl(person.getPhotoUrl())
                : null;
        String securePhotoUrl = generateSecurePhotoUrl(photoUrl);

        var aliasName = person != null && person.getAlias() != null ? person.getAlias().getAliasName() : null;
        Set<String> roleNames = account.getRoles().stream().map(Role::getValue).collect(Collectors.toSet());

        LanguageDTO languageDTO = new LanguageDTO(
                account.getLanguageCode(),
                account.getLanguageName()
        );

        AccountPreferenceDTO accountPreferenceDTO = new AccountPreferenceDTO(
                languageDTO
        );

        return new UserResponseDTO(
                name,
                securePhotoUrl,
                aliasName,
                roleNames,
                accountPreferenceDTO
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}
