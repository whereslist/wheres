package com.wheres.api.account.infrastructure.security.adapter;

import com.wheres.api.account.application.port.CustomUserDetailsPort;
import com.wheres.api.account.domain.model.CustomUserDetails;
import com.wheres.api.account.domain.repository.AccountRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class SpringSecurityUserDetailsAdapter implements CustomUserDetailsPort {

    private final AccountRepository accountRepository;

    public SpringSecurityUserDetailsAdapter(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return this.accountRepository
                .findByUsername(username)
                .map(CustomUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Username not found: " + username));
    }
}
