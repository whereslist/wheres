package com.whereslist.api.place.boundary;

import com.whereslist.api.address.boundary.AddressRequestDTO;
import com.whereslist.api.closedDays.ClosedDayRequestDTO;
import com.whereslist.api.openingHour.OpeningHourRequestDTO;

import java.util.List;

public record PlaceCreateRequestDTO(boolean agrees, String placeAlias, String name, AddressRequestDTO address,
                                    String countryCode, String phoneNumber, Long categoryId,
                                    List<OpeningHourRequestDTO> openingHours,
                                    List<ClosedDayRequestDTO> closedDays, boolean isCommercial, boolean isMobile,
                                    boolean isNature,
                                    boolean isResidence, boolean isPublicSpace) {
}
