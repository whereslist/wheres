package com.whereslist.api.place;

import java.util.List;

import com.whereslist.api.address.AddressRequestDTO;
import com.whereslist.api.alias.AliasRequestDTO;
import com.whereslist.api.openingHour.OpeningHourRequestDTO;

public record PlaceRequestDTO(AliasRequestDTO aliasRequestDTO, String name, AddressRequestDTO addressRequestDTO,
		String countryCode, String phoneNumber, Long categoryId, List<OpeningHourRequestDTO> openingHours,
		boolean isCommercial, boolean isMobile, boolean isNature, boolean isResidence, boolean isPublicSpace) {
}
