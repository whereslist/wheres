package com.whereslist.api.placeOwner.domain.repository;

import com.whereslist.api.account.entity.Account;
import com.whereslist.api.placeOwner.domain.entity.PlaceOwner;

import java.util.Optional;

public interface PlaceOwnerRepository {

    Optional<PlaceOwner> findById(Long ownerId);

    Optional<PlaceOwner> findPlaceOwnerByAccount(Account account);

    PlaceOwner create(PlaceOwner placeOwner);
}
