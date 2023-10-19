package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.OwnerAccount;

public interface OwnerAccountRepository extends JpaRepository<OwnerAccount, Long> {

}
