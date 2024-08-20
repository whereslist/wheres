package com.whereslist.api.account;

import com.whereslist.api.shared.enumerator.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * UserDetail implements the UserDetails interface for Spring Security
 * integration.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public class UserDetail implements UserDetails {

    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = -6676620567638122748L;

    private final Account account;

    public UserDetail(Account account) {
        this.account = account;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();

        for (Role role : this.account.getRoles()) {
            authorities.add(new SimpleGrantedAuthority(role.name()));
        }

        return authorities;
    }

    @Override
    public String getPassword() {
        return this.account.getPassword();
    }

    @Override
    public String getUsername() {
        return this.account.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return this.account.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.account.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return this.account.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return this.account.isEnabled();
    }

    public Account getAccount() {
        return account;
    }

}
