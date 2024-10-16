package com.whereslist.api.placeOwner;

import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import com.whereslist.api.placeOwner.control.PlaceOwnerRepository;
import com.whereslist.api.placeOwner.entity.PlaceOwner;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Validated
@Service
public class PlaceOwnerService {
	private final PlaceOwnerRepository placeOwnerRepository;

	public PlaceOwnerService(PlaceOwnerRepository placeOwnerRepository) {
		this.placeOwnerRepository = placeOwnerRepository;
	}

	public PlaceOwner findById(@NonNull Long ownerId) {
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
