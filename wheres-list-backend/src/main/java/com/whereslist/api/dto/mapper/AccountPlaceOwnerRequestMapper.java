package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountPlaceOwnerRequestDTO;
import com.whereslist.api.model.AccountPlaceOwner;

@Component
public class AccountPlaceOwnerRequestMapper {

	public AccountPlaceOwnerRequestDTO toDTO(AccountPlaceOwner accountPlaceOwner) {

		if (accountPlaceOwner == null) {
			return null;
		}

		return new AccountPlaceOwnerRequestDTO(accountPlaceOwner.getPlaceId());

	}

	public AccountPlaceOwner toPlaceOwnerAccount(AccountPlaceOwnerRequestDTO accountPlaceOwnerRequestDTO) {

		if (accountPlaceOwnerRequestDTO == null) {
			return null;
		}

		AccountPlaceOwner accountPlaceOwner = new AccountPlaceOwner();

		if (accountPlaceOwnerRequestDTO.placeId() != null) {
			accountPlaceOwner.setPlaceId(accountPlaceOwnerRequestDTO.placeId());
		}

		return accountPlaceOwner;

	}

}
