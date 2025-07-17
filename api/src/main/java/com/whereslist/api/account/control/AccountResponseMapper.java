package com.whereslist.api.account.control;

import com.whereslist.api.account.boundary.AccountPreferenceDTO;
import com.whereslist.api.account.boundary.AccountResponseDTO;
import com.whereslist.api.account.boundary.UserAccountResponseDTO;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import com.whereslist.api.nationality.application.dto.NationalityResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AccountResponseMapper {

    @Value("${file.upload.base-url}")
    private String baseUrl;

    public AccountResponseDTO toDTO(Account account, NationalityResponseDTO nationalityResponseDTO) {

        if (account == null) {
            return null;
        }

        return new AccountResponseDTO(account.getUsername(), account.getFirstName(), account.getLastName(),
                account.getAccountSecurityDetail().getCountryIDNumber(), account.getAccountSecurityDetail().getDateOfBirth(),
                account.getAccountSecurityDetail().getGender().getValue(),
                nationalityResponseDTO,
                account.isEnabled());
    }

    /**
     * Converts an Account entity into a UserAccountResponseDTO.
     *
     * @param account The Account entity to be converted.
     * @return A UserAccountResponseDTO containing the relevant data.
     */
    public UserAccountResponseDTO toUserAccountDTO(Account account, AccountPreferenceDTO accountPreferenceDTO) {
        if (account == null) {
            return null;
        }

        String name = account.getPerson() != null ? account.getPerson().getName() : null;
        String photoUrl = null;
        if (account.getPerson() != null && account.getPerson().getPhotoUrl() != null) {
            photoUrl = baseUrl + account.getPerson().getPhotoUrl();
        }
        String aliasName = (account.getPerson() != null && account.getPerson().getAliasEntity() != null) ?
                account.getPerson().getAliasEntity().getAliasName() : null;

        Set<String> roleNames = account.getRoles()
                .stream()
                .map(Role::getValue)
                .collect(Collectors.toSet());

        return new UserAccountResponseDTO(name, photoUrl, aliasName, roleNames, accountPreferenceDTO);
    }


}
