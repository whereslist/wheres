package com.wheres.api.place.application.dto;

import com.wheres.api.address.application.dto.AddressRequestDTO;
import com.wheres.api.openingHour.application.dto.ClosedDayRequestDTO;
import com.wheres.api.openingHour.application.dto.OpeningHourRequestDTO;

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
