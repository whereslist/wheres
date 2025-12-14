package com.wheres.api.account.domain.repository;

import com.wheres.api.account.domain.entity.Account;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

    Account save(Account account);

    Optional<Account> findByUsername(String username);

    Optional<Account> findById(UUID id);

    void deleteById(UUID id);

    boolean existsByUsername(String username);
}
