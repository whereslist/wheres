package com.wheres.api.placeOwner.infrastructure.persistence;

import com.wheres.api.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataPlaceOwnerRepository extends JpaRepository<PlaceOwnerEntity, Long> {
    Optional<PlaceOwnerEntity> findByAccount(Account account);
}
