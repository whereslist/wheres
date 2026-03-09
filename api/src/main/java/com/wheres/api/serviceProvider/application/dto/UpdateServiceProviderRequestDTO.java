package com.wheres.api.serviceProvider.application.dto;

import com.wheres.api.address.application.dto.NewAddressDTO;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record UpdateServiceProviderRequestDTO(
        @Size(max = 100)
        String name,

        @Size(max = 300)
        String description,

        @Size(max = 2000)
        String about,

        UUID categoryId,

        @Size(max = 5, message = "Maximum 5 tags allowed")
        List<@Size(max = 100) String> tags,

        String photoUrl,

        @Size(max = 50)
        String contactPhone,

        @Size(max = 255)
        String contactEmail,

        NewAddressDTO address,

        Integer experienceYears,

        List<@Size(max = 50) String> languages,

        Map<@Size(max = 50) String, @Size(max = 500) String> socialLinks,

        @Size(max = 300)
        String availabilityNote,

        @Size(max = 200)
        String responseTimeNote,

        List<@Size(max = 2000) String> galleryUrls
) {
}
