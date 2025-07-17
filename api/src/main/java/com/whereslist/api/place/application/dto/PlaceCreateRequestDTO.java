package com.whereslist.api.place.application.dto;

import com.whereslist.api.address.application.dto.AddressRequestDTO;
import com.whereslist.api.openingHour.application.dto.ClosedDayRequestDTO;
import com.whereslist.api.openingHour.application.dto.OpeningHourRequestDTO;

import java.util.List;

public record PlaceCreateRequestDTO(boolean agrees,
                                    String placeAlias,
                                    String name,
                                    AddressRequestDTO address,
                                    String countryCode,
                                    String phoneNumber,
                                    Long categoryId,
                                    List<OpeningHourRequestDTO> openingHours,
                                    List<ClosedDayRequestDTO> closedDays,
                                    boolean isCommercial,
                                    boolean isMobile,
                                    boolean isNature,
                                    boolean isResidence,
                                    boolean isPublicSpace) {
}
