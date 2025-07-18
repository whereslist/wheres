package com.wheres.api.placeOwner.domain.repository;

import com.wheres.api.account.entity.Account;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;

import java.util.Optional;

public interface PlaceOwnerRepository {

    Optional<PlaceOwner> findById(Long ownerId);

    Optional<PlaceOwner> findPlaceOwnerByAccount(Account account);

    PlaceOwner create(PlaceOwner placeOwner);
}
