package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.OwnerAccountCreateRequestDTO;
import com.whereslist.api.model.OwnerAccount;

@Component
public class OwnerAccountCreateRequestMapper {

	public OwnerAccountCreateRequestDTO toDTO(OwnerAccount ownerAccount) {

		if (ownerAccount == null) {
			return null;
		}

		return new OwnerAccountCreateRequestDTO(ownerAccount.getPlaceId());

	}

	public OwnerAccount toOwnerAccount(OwnerAccountCreateRequestDTO ownerAccountCreateRequestDTO) {

		if (ownerAccountCreateRequestDTO == null) {
			return null;
		}

		OwnerAccount ownerAccount = new OwnerAccount();

		if (ownerAccountCreateRequestDTO.placeId() != null) {
			ownerAccount.setPlaceId(ownerAccountCreateRequestDTO.placeId());
		}

		return ownerAccount;

	}

}
