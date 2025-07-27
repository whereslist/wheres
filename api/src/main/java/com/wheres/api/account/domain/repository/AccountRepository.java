package com.wheres.api.account.domain.repository;

import com.wheres.api.account.domain.entity.Account;

import java.util.Optional;

public interface AccountRepository {

    Account save(Account account);

    Optional<Account> findByUsername(String username);

    Optional<Account> findById(Long id);

    void deleteById(Long id);

    boolean existsByUsername(String username);
}
