package com.whereslist.api.placeOwner;

import java.util.Optional;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.account.Account;
import com.whereslist.api.place.Place;
import com.whereslist.api.shared.enumerator.Role;
import com.whereslist.api.shared.exception.RecordNotFoundException;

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

		if (placeOwner.getAccount().getRole().equals(Role.ROLE_USER)) {
			placeOwner.getAccount().setRole(Role.ROLE_ADMIN);
		}

		return placeOwnerRepository.save(placeOwner);
	}
	
	public PlaceOwner addPlace(PlaceOwner placeOwner, Place place) {
		placeOwner.getPlaces().add(place);
		return placeOwnerRepository.save(placeOwner);
	}

}
