package com.whereslist.api.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.dto.OwnerAccountCreateRequestDTO;
import com.whereslist.api.dto.mapper.OwnerAccountCreateRequestMapper;
import com.whereslist.api.exception.AccessForbiddenException;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.model.OwnerAccount;
import com.whereslist.api.model.Place;
import com.whereslist.api.model.Role;
import com.whereslist.api.repository.OwnerAccountRepository;

import jakarta.transaction.Transactional;

@Validated
@Service
public class OwnerAccountService {
	private final OwnerAccountRepository ownerAccountRepository;
	private final AccountService accountService;
	private final PlaceService placeService;
	private final OwnerAccountCreateRequestMapper ownerAccountCreateRequestMapper;

	public OwnerAccountService(OwnerAccountRepository ownerAccountRepository, AccountService accountService,
			PlaceService placeService, OwnerAccountCreateRequestMapper ownerAccountCreateRequestMapper) {
		this.ownerAccountRepository = ownerAccountRepository;
		this.accountService = accountService;
		this.placeService = placeService;
		this.ownerAccountCreateRequestMapper = ownerAccountCreateRequestMapper;
	}

	public Optional<OwnerAccount> findById(Long ownerId) {
		Account authenticatedAccount = accountService.findByUsername()
				.orElseThrow(() -> new RecordNotFoundException("Account"));

		return ownerAccountRepository.findById(ownerId)
				.filter(ownerAccount -> authenticatedAccount.getId().equals(ownerId));
	}

	@Transactional
	public OwnerAccount create(OwnerAccountCreateRequestDTO ownerAccountCreateRequestDTO) {
		OwnerAccount ownerAccount = ownerAccountCreateRequestMapper.toOwnerAccount(ownerAccountCreateRequestDTO);

		Account authenticatedAccount = accountService.findByUsername()
				.orElseThrow(() -> new RecordNotFoundException("Account"));

		Long placeId = ownerAccount.getPlaceId();
		verifyAccountAuthorizationForPlace(authenticatedAccount, placeId);

		placeService.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId)).getFilter()
				.setRequested(true);

		if (authenticatedAccount.getRole().equals(Role.ROLE_USER)) {
			authenticatedAccount.setRole(Role.ROLE_ADMIN);
		}

		ownerAccount.setAccount(authenticatedAccount);
		return ownerAccountRepository.save(ownerAccount);
	}

	public Optional<OwnerAccount> update(Long ownerId, OwnerAccount ownerAccount) {
		Account authenticatedAccount = accountService.findByUsername()
				.orElseThrow(() -> new RecordNotFoundException("Account"));

		return ownerAccountRepository.findById(ownerId)
				.filter(existingOwner -> authenticatedAccount.getId().equals(ownerId))
				.map(existingOwner -> {
					Long placeId = ownerAccount.getPlaceId();
					verifyAccountAuthorizationForPlace(authenticatedAccount, placeId);
					existingOwner.setPlaceId(placeId);
					return ownerAccountRepository.save(existingOwner);
				});
	}

	@Transactional
	public boolean delete(Long ownerId) {
		Account authenticatedAccount = accountService.findByUsername()
				.orElseThrow(() -> new RecordNotFoundException("Account"));

		if (authenticatedAccount.getId().equals(ownerId)) {

			OwnerAccount ownerAccount = ownerAccountRepository.findById(ownerId)
					.orElseThrow(() -> new RecordNotFoundException(ownerId));

			placeService.delete(ownerAccount.getPlaceId());

			ownerAccountRepository.deleteById(ownerId);
			return true;
		}
		return false;
	}

	public void verifyAccountAuthorizationForPlace(Account authenticatedAccount, Long placeId) {

		Place existingPlace = placeService.findById(placeId)
				.orElseThrow(() -> new RecordNotFoundException(placeId));

		if (!authenticatedAccount.getId().equals(existingPlace.getAccountId())) {
			throw new AccessForbiddenException();
		}

	}

}
