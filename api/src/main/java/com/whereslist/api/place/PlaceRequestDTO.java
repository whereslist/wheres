package com.whereslist.api.place;

import com.whereslist.api.address.AddressRequestDTO;
import com.whereslist.api.alias.AliasRequestDTO;
import com.whereslist.api.shared.model.Filter;
import com.whereslist.api.shared.model.PhoneNumber;

public record PlaceRequestDTO(AliasRequestDTO aliasRequestDTO, String name, byte[] photo,
		AddressRequestDTO addressRequestDTO, PhoneNumber phoneNumber, Long categoryId, Filter filter) {

}
