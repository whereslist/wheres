package com.whereslist.api.placeOwner.control;

import com.whereslist.api.account.entity.Account;
import com.whereslist.api.placeOwner.entity.PlaceOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlaceOwnerRepository extends JpaRepository<PlaceOwner, Long> {
	 Optional<PlaceOwner> findByAccount(Account account);
}
