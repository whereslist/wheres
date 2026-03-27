package com.wheres.api.serviceProvider.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.serviceProvider.application.dto.ServiceProviderResponseDTO;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.review.application.dto.ReviewSummaryDTO;
import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class ServiceProviderPresenter {

    private final StorageGateway storageGateway;

    public ServiceProviderPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public ServiceProviderResponseDTO toResponseDTO(ServiceProvider profile, boolean isFollowing, boolean isFavorite, long followersCount) {
        String photoUrl = profile.getPhotoUrl() != null
                ? resolvePhotoUrl(profile.getPhotoUrl())
                : null;

        ReviewSummaryDTO reviewSummary = toReviewSummaryDTO(profile.getReviewSummary());
        AddressResponseDTO addressDto = buildAddressResponseDTO(profile.getAddress());

        String categoryName = profile.getCategory() != null ? profile.getCategory().getName(LocaleContextHolder.getLocale()) : null;

        List<String> galleryUrls = profile.getGalleryUrls() == null ? List.of()
                : profile.getGalleryUrls().stream().map(this::resolvePhotoUrl).toList();

        return new ServiceProviderResponseDTO(
            profile.getAliasName(),
            profile.getName(),
            profile.getDescription(),
            profile.getAbout(),
            categoryName,
            profile.getTags(),
            galleryUrls,
            photoUrl,
            new ContactInfoDTO(
                    profile.getContactInfo() != null ? profile.getContactInfo().getPhones() : java.util.List.of(),
                    profile.getContactInfo() != null ? profile.getContactInfo().getEmails() : java.util.List.of()),
            addressDto,
            profile.getExperienceYears(),
            profile.getStartingPrice(),
            profile.getLanguages(),
            profile.getSocialLinks(),
            profile.getAvailabilityNote(),
            profile.getResponseTimeNote(),
            profile.getVerified(),
            reviewSummary,
            isFollowing,
            isFavorite,
            followersCount,
            profile.getCreatedAt()
        );
    }

    private AddressResponseDTO buildAddressResponseDTO(Address address) {
        if (address == null) return null;

        AddressResponseDTO.CountryDTO countryDto = null;
        if (address.getCountry() != null) {
            var locale = LocaleContextHolder.getLocale();
            countryDto = new AddressResponseDTO.CountryDTO(
                    address.getCountry().getCountryCode(),
                    address.getCountry().getCountryCodeAlpha2(),
                    address.getCountry().getName(locale)
            );
        }

        AddressResponseDTO.RegionDTO regionDto = null;
        var region = address.getRegion();
        if (region == null && address.getStreet() != null && address.getStreet().getCity() != null) {
            region = address.getStreet().getCity().getRegion();
        }
        if (region != null) {
            var locale = LocaleContextHolder.getLocale();
            regionDto = new AddressResponseDTO.RegionDTO(
                    region.getRegionShortCode(),
                    region.getName(locale)
            );
        }

        return new AddressResponseDTO(
                address.getId(),
                address.getDisplayAddressOrFallback(),
                address.getLatitude(),
                address.getLongitude(),
                address.getNumber(),
                address.getUnitNumber(),
                countryDto,
                regionDto
        );
    }

    private String resolvePhotoUrl(String photoPath) {
        if (photoPath == null) return null;
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) return photoPath;
        return storageGateway.generateTemporaryAccessUrl(photoPath, Duration.ofMinutes(5));
    }

    private ReviewSummaryDTO toReviewSummaryDTO(ReviewSummary summary) {
        if (summary == null || summary.getReviewsQuantity() == 0) {
            return new ReviewSummaryDTO(0, null, null, null, null, null, null, null);
        }
        return new ReviewSummaryDTO(
                summary.getReviewsQuantity(),
                summary.getScore() != null ? summary.getScore().doubleValue() : null,
                summary.getRecommendationPercentage(),
                null, null, null, null, null
        );
    }
}
