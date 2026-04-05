package com.wheres.api.account.application.dto;

import java.util.List;

public record OwnerLinkableEntitiesResponseDTO(
        List<OwnerLinkableEntityOptionDTO> services,
        List<OwnerLinkableEntityOptionDTO> products,
        List<OwnerLinkableEntityOptionDTO> announcements,
        List<OwnerLinkableEntityOptionDTO> activities
) {
}
