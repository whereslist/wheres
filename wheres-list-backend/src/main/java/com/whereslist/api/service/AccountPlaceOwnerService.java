package com.whereslist.api.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.dto.AccountPlaceOwnerRequestDTO;
import com.whereslist.api.dto.mapper.AccountPlaceOwnerRequestMapper;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.model.AccountPlaceOwner;
import com.whereslist.api.model.Role;
import com.whereslist.api.repository.AccountPlaceOwnerRepository;

import jakarta.transaction.Transactional;

@Validated
@Service
public class AccountPlaceOwnerService {
	private static final String ACCOUNT = "Account";
	private final AccountPlaceOwnerRepository accountPlaceOwnerRepository;
	private final AccountService accountService;
	private final PlaceService placeService;
	private final AccountPlaceOwnerRequestMapper accountPlaceOwnerRequestMapper;

	public AccountPlaceOwnerService(AccountPlaceOwnerRepository accountPlaceOwnerRepository,
			AccountService accountService, PlaceService placeService,
			AccountPlaceOwnerRequestMapper accountPlaceOwnerRequestMapper) {
		this.accountPlaceOwnerRepository = accountPlaceOwnerRepository;
		this.accountService = accountService;
		this.placeService = placeService;
		this.accountPlaceOwnerRequestMapper = accountPlaceOwnerRequestMapper;
	}

	public Optional<AccountPlaceOwner> findById(Long ownerId) {
		Account authenticatedAccount = accountService.findAuthenticatedAccount()
				.orElseThrow(() -> new RecordNotFoundException(ACCOUNT));

		return accountPlaceOwnerRepository.findById(ownerId)
				.filter(ownerAccount -> authenticatedAccount.getId().equals(ownerId));
	}

	@Transactional
	public AccountPlaceOwner create(AccountPlaceOwnerRequestDTO accountPlaceOwnerRequestDTO) {
		AccountPlaceOwner accountPlaceOwner = accountPlaceOwnerRequestMapper
				.toPlaceOwnerAccount(accountPlaceOwnerRequestDTO);

		Account authenticatedAccount = accountService.findAuthenticatedAccount()
				.orElseThrow(() -> new RecordNotFoundException(ACCOUNT));

		Long placeId = accountPlaceOwner.getPlaceId();
		placeService.verifyAccountAuthorizationForPlace(authenticatedAccount, placeId);

		placeService.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId)).getFilter()
				.setRequested(true);

		if (authenticatedAccount.getRole().equals(Role.ROLE_USER)) {
			authenticatedAccount.setRole(Role.ROLE_ADMIN);
		}

		accountPlaceOwner.setAccount(authenticatedAccount);
		return accountPlaceOwnerRepository.save(accountPlaceOwner);
	}

	@Transactional
	public Optional<AccountPlaceOwner> update(Long ownerId, AccountPlaceOwnerRequestDTO accountPlaceOwnerRequestDTO) {
		Account authenticatedAccount = accountService.findAuthenticatedAccount()
				.orElseThrow(() -> new RecordNotFoundException(ACCOUNT));

		return accountPlaceOwnerRepository.findById(ownerId)
				.filter(existingOwner -> authenticatedAccount.getId().equals(ownerId)).map(existingOwner -> {
					AccountPlaceOwner accountPlaceOwner = accountPlaceOwnerRequestMapper
							.toPlaceOwnerAccount(accountPlaceOwnerRequestDTO);
					Long placeId = accountPlaceOwner.getPlaceId();
					placeService.verifyAccountAuthorizationForPlace(authenticatedAccount, placeId);
					existingOwner.setPlaceId(placeId);
					return accountPlaceOwnerRepository.save(existingOwner);
				});
	}

	@Transactional
	public boolean delete(Long ownerId) {
		Account authenticatedAccount = accountService.findAuthenticatedAccount()
				.orElseThrow(() -> new RecordNotFoundException(ACCOUNT));

		if (authenticatedAccount.getId().equals(ownerId)) {

			AccountPlaceOwner accountPlaceOwner = accountPlaceOwnerRepository.findById(ownerId)
					.orElseThrow(() -> new RecordNotFoundException(ownerId));

			placeService.delete(accountPlaceOwner.getPlaceId());

			accountPlaceOwnerRepository.deleteById(ownerId);
			return true;
		}
		return false;
	}

}
