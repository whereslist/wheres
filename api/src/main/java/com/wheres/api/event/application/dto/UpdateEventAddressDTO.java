package com.wheres.api.event.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import jakarta.validation.Valid;

import java.util.UUID;

public record UpdateEventAddressDTO(
        UUID placeId,
        String placeAliasName,
        @Valid NewAddressDTO address
) {}
