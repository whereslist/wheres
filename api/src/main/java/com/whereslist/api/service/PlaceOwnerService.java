package com.whereslist.api.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.dto.PlaceOwnerRequestDTO;
import com.whereslist.api.dto.mapper.PlaceOwnerRequestMapper;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.model.PlaceOwner;
import com.whereslist.api.model.Role;
import com.whereslist.api.repository.PlaceOwnerRepository;

import jakarta.transaction.Transactional;

@Validated
@Service
public class PlaceOwnerService {
	private static final String ACCOUNT = "Account";
	private final PlaceOwnerRepository placeOwnerRepository;
	private final AccountService accountService;
	private final PlaceService placeService;
	private final PlaceOwnerRequestMapper placeOwnerRequestMapper;

	public PlaceOwnerService(PlaceOwnerRepository placeOwnerRepository, AccountService accountService,
			PlaceService placeService, PlaceOwnerRequestMapper placeOwnerRequestMapper) {
		this.placeOwnerRepository = placeOwnerRepository;
		this.accountService = accountService;
		this.placeService = placeService;
		this.placeOwnerRequestMapper = placeOwnerRequestMapper;
	}

	public Optional<PlaceOwner> findById(Long ownerId) {
		Account authenticatedAccount = accountService.getAuthenticatedAccount()
				.orElseThrow(() -> new RecordNotFoundException(ACCOUNT));

		return placeOwnerRepository.findById(ownerId)
				.filter(ownerAccount -> authenticatedAccount.getId().equals(ownerId));
	}

	@Transactional
	public PlaceOwner create(PlaceOwnerRequestDTO placeOwnerRequestDTO) {
		PlaceOwner placeOwner = placeOwnerRequestMapper.toPlaceOwner(placeOwnerRequestDTO);

		Account authenticatedAccount = accountService.getAuthenticatedAccount()
				.orElseThrow(() -> new RecordNotFoundException(ACCOUNT));

		Long placeId = placeOwner.getPlaceId();
		placeService.verifyAccountAuthorizationForPlace(authenticatedAccount, placeId);

		placeService.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId)).getFilter()
				.setRequested(true);

		if (authenticatedAccount.getRole().equals(Role.ROLE_USER)) {
			authenticatedAccount.setRole(Role.ROLE_ADMIN);
		}

		placeOwner.setAccount(authenticatedAccount);
		return placeOwnerRepository.save(placeOwner);
	}

	@Transactional
	public Optional<PlaceOwner> update(Long ownerId, PlaceOwnerRequestDTO placeOwnerRequestDTO) {
		Account authenticatedAccount = accountService.getAuthenticatedAccount()
				.orElseThrow(() -> new RecordNotFoundException(ACCOUNT));

		return placeOwnerRepository.findById(ownerId)
				.filter(existingOwner -> authenticatedAccount.getId().equals(ownerId)).map(existingOwner -> {
					PlaceOwner placeOwner = placeOwnerRequestMapper.toPlaceOwner(placeOwnerRequestDTO);
					Long placeId = placeOwner.getPlaceId();
					placeService.verifyAccountAuthorizationForPlace(authenticatedAccount, placeId);
					existingOwner.setPlaceId(placeId);
					return placeOwnerRepository.save(existingOwner);
				});
	}

	@Transactional
	public boolean delete(Long ownerId) {
		Account authenticatedAccount = accountService.getAuthenticatedAccount()
				.orElseThrow(() -> new RecordNotFoundException(ACCOUNT));

		if (authenticatedAccount.getId().equals(ownerId)) {

			PlaceOwner placeOwner = placeOwnerRepository.findById(ownerId)
					.orElseThrow(() -> new RecordNotFoundException(ownerId));

			placeService.delete(placeOwner.getPlaceId());

			placeOwnerRepository.deleteById(ownerId);
			return true;
		}
		return false;
	}

}
