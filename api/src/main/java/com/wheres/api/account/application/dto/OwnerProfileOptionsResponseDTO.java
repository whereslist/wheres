package com.wheres.api.account.application.dto;

import java.util.List;

public record OwnerProfileOptionsResponseDTO(
        OwnerProfileOptionDTO person,
        List<OwnerProfileOptionDTO> places,
        List<OwnerProfileOptionDTO> events,
        List<OwnerProfileOptionDTO> communities,
        List<OwnerProfileOptionDTO> serviceProviders
) {
}
