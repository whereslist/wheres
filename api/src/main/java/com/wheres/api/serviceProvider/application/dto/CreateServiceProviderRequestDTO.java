package com.wheres.api.serviceProvider.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;

public record CreateServiceProviderRequestDTO(
        @NotBlank
        @Size(max = 100)
        String name,

        @Size(max = 300)
        String description,

        @NotNull(message = "Category is required")
        UUID categoryId,

        @Size(max = 5, message = "Maximum 5 tags allowed")
        List<@Size(max = 100) String> tags,

        String photoUrl,

        @Size(max = 50)
        String contactPhone,

        @Size(max = 255)
        String contactEmail,

        @NotNull(message = "Address is required")
        @Valid
        NewAddressDTO address,

        Integer experienceYears,
        PriceEmbeddable startingPrice,

        List<@Size(max = 50) String> languages,

        Map<@Size(max = 50) String, @Size(max = 500) String> socialLinks,

        @Size(max = 300)
        String availabilityNote,

        @Size(max = 200)
        String responseTimeNote,

        List<@Size(max = 2000) String> galleryUrls
) {
}
