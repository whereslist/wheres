package com.wheres.api.account.domain.entity;

import com.wheres.api.account.domain.model.Role;
import com.wheres.api.accountPreference.domain.entity.AccountPreference;
import com.wheres.api.accountSecurityDetail.domain.entity.AccountSecurityDetail;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.shared.enumerator.Gender;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "firstName"})
public class Account implements Serializable {
    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = 221625420706334299L;
    private Long id;
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private Set<Role> roles = new HashSet<>();
    @Setter(AccessLevel.NONE)
    private Person person;
    @Setter(AccessLevel.NONE)
    private AccountPreference accountPreference;
    @Setter(AccessLevel.NONE)
    private AccountSecurityDetail accountSecurityDetail;
    private boolean isAccountNonExpired;
    private boolean isAccountNonLocked;
    private boolean isCredentialsNonExpired;
    private boolean isEnabled;

    public Account(String username, String encodedPassword, String firstName, String lastName) {
        this.username = username;
        this.password = encodedPassword;
        this.firstName = firstName;
        this.lastName = lastName;
        this.roles.add(Role.ROLE_USER);
        this.isAccountNonExpired = true;
        this.isAccountNonLocked = true;
        this.isCredentialsNonExpired = true;
        this.isEnabled = true;
    }

    public void addRole(Role role) {
        this.roles.add(role);
    }

    public void setPerson(Person person) {
        this.person = person;
        if (person != null) {
            person.setAccount(this);
        }
    }

    public void setAccountPreference(AccountPreference accountPreference) {
        this.accountPreference = accountPreference;
        if (accountPreference != null) {
            accountPreference.setAccount(this);
        }
    }

    public void setAccountSecurityDetail(AccountSecurityDetail accountSecurityDetail) {
        this.accountSecurityDetail = accountSecurityDetail;
        if (accountSecurityDetail != null) {
            accountSecurityDetail.setAccount(this);
        }
    }

    public LocalDate getDateOfBirth() {
        return accountSecurityDetail.getDateOfBirth();
    }

    public Gender getGender() {
        return accountSecurityDetail.getGender();
    }

    public Long getNationalityId() {
        return accountSecurityDetail.getNationality().getId();
    }

    public String getNationalityName(Locale locale) {
        return accountSecurityDetail.getNationality().getName(locale);
    }

    public String getLanguageCode() {
        return accountPreference.getLanguageCode();
    }

    public String getLanguageName() {
        return accountPreference.getLanguageName();
    }
}