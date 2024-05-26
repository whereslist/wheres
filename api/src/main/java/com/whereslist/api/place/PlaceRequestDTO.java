package com.whereslist.api.place;

import java.util.List;

import com.whereslist.api.address.AddressRequestDTO;
import com.whereslist.api.closedDays.ClosedDayRequestDTO;
import com.whereslist.api.openingHour.OpeningHourRequestDTO;

public record PlaceRequestDTO(boolean agrees, String placeAlias, String name, AddressRequestDTO address,
		String countryCode, String phoneNumber, Long categoryId, List<OpeningHourRequestDTO> openingHours,
		List<ClosedDayRequestDTO> closedDays, boolean isCommercial, boolean isMobile, boolean isNature,
		boolean isResidence, boolean isPublicSpace) {
}
