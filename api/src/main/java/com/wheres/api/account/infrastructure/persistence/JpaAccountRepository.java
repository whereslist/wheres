package com.wheres.api.account.infrastructure.persistence;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.account.infrastructure.mapper.AccountMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaAccountRepository implements AccountRepository {

    private final SpringDataAccountRepository springDataAccountRepository;
    private final AccountMapper accountMapper;

    public JpaAccountRepository(SpringDataAccountRepository springDataAccountRepository,
                                AccountMapper accountMapper) {
        this.springDataAccountRepository = springDataAccountRepository;
        this.accountMapper = accountMapper;
    }

    @Override
    public Account save(Account account) {
        AccountEntity entity = accountMapper.toEntity(account);
        AccountEntity savedEntity = springDataAccountRepository.save(entity);
        return accountMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Account> findByUsername(String username) {
        return springDataAccountRepository.findByUsername(username)
                .map(accountMapper::toDomain);
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return springDataAccountRepository.findById(id)
                .map(accountMapper::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        springDataAccountRepository.deleteById(id);
    }

    @Override
    public boolean existsByUsername(String username) {
        return springDataAccountRepository.existsByUsername(username);
    }
}