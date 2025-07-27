package com.wheres.api.account.domain.entity;

import com.wheres.api.account.domain.model.Role;
import com.wheres.api.accountPreferece.domain.entity.AccountPreference;
import com.wheres.api.accountSecurityDetail.domain.entity.AccountSecurityDetail;
import com.wheres.api.person.domain.entity.Person;
import lombok.*;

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
public class Account {
    private Long id;
    private String username;
    @Setter(AccessLevel.NONE)
    private String password;
    private String firstName;
    private String lastName;
    private Set<Role> roles = new HashSet<>();
    private Person person;
    private AccountPreference accountPreference;
    private AccountSecurityDetail accountSecurityDetail;
    private boolean isAccountNonExpired;
    private boolean isAccountNonLocked;
    private boolean isCredentialsNonExpired;
    private boolean isEnabled;

    public Account(String username, String encodedPassword, String firstName, String lastName) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank.");
        }
        if (encodedPassword == null || encodedPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be blank.");
        }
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

    public void setPassword(String newEncodedPassword) {
        if (newEncodedPassword == null || newEncodedPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be blank.");
        }
        this.password = newEncodedPassword;
    }

    public void addRole(Role role) {
        this.roles.add(role);
    }

    public void disableAccount() {
        this.isEnabled = false;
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