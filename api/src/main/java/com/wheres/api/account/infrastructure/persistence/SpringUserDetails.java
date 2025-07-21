package com.wheres.api.account.infrastructure.persistence;

import com.wheres.api.account.domain.model.Role;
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
public record SpringUserDetails(AccountEntity accountEntity) implements UserDetails {

    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = -6676620567638122748L;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();

        for (Role role : this.accountEntity.getRoles()) {
            authorities.add(new SimpleGrantedAuthority(role.name()));
        }

        return authorities;
    }

    @Override
    public String getPassword() {
        return this.accountEntity.getPassword();
    }

    @Override
    public String getUsername() {
        return this.accountEntity.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return this.accountEntity.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.accountEntity.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return this.accountEntity.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return this.accountEntity.isEnabled();
    }

}
