package com.whereslist.api.placeOwner;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.account.Account;

public interface PlaceOwnerRepository extends JpaRepository<PlaceOwner, Long> {
	 Optional<PlaceOwner> findByAccount(Account account);
}
