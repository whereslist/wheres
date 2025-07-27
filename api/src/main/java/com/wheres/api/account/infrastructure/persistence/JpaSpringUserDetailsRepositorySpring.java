package com.wheres.api.account.infrastructure.persistence;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;

@Repository
public class JpaSpringUserDetailsRepositorySpring implements SpringUserDetailsRepository {

    private final SpringDataAccountRepository springDataAccountRepository;

    public JpaSpringUserDetailsRepositorySpring(SpringDataAccountRepository springDataAccountRepository) {
        this.springDataAccountRepository = springDataAccountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return this.springDataAccountRepository
                .findByUsername(username)
                .map(SpringUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Username not found: " + username));
    }
}
