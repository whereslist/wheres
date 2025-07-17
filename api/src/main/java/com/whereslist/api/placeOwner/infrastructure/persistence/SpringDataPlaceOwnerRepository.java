package com.whereslist.api.placeOwner.infrastructure.persistence;

import com.whereslist.api.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SpringDataPlaceOwnerRepository extends JpaRepository<PlaceOwnerEntity, Long> {
	 Optional<PlaceOwnerEntity> findByAccount(Account account);
}
