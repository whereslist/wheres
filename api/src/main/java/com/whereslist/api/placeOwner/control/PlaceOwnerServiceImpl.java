package com.whereslist.api.placeOwner.control;

import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import com.whereslist.api.placeOwner.boundary.PlaceOwnerService;
import com.whereslist.api.placeOwner.entity.PlaceOwner;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Validated
@Service
public class PlaceOwnerServiceImpl implements PlaceOwnerService {

    private final PlaceOwnerRepository placeOwnerRepository;

    public PlaceOwnerServiceImpl(PlaceOwnerRepository placeOwnerRepository) {
        this.placeOwnerRepository = placeOwnerRepository;
    }

    public PlaceOwner findById(Long ownerId) {
        return placeOwnerRepository.findById(ownerId).orElseThrow(() -> new RecordNotFoundException(ownerId));
    }

    public Optional<PlaceOwner> findPlaceOwnerByAccount(Account account) {
        return placeOwnerRepository.findByAccount(account);
    }

    public PlaceOwner create(PlaceOwner placeOwner) {

        if (placeOwner.getAccount().getRoles().contains(Role.ROLE_USER)) {
            placeOwner.getAccount().getRoles().add(Role.ROLE_PLACE_OWNER);
        }

        return placeOwnerRepository.save(placeOwner);
    }

}
