package com.whereslist.api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Account;

public interface AccountRepository extends JpaRepository<Account, Long>{
	  Optional<Account> findByUsername(String username);
}
