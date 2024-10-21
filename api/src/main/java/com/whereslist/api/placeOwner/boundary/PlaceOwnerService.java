package com.whereslist.api.placeOwner.boundary;

import com.whereslist.api.account.entity.Account;
import com.whereslist.api.placeOwner.entity.PlaceOwner;

import java.util.Optional;

public interface PlaceOwnerService {

    PlaceOwner findById(Long ownerId);

    Optional<PlaceOwner> findPlaceOwnerByAccount(Account account);

    PlaceOwner create(PlaceOwner placeOwner);

}
