package com.wheres.api.place.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.place.application.dto.ParentPlaceDTO;
import com.wheres.api.place.application.dto.PlaceFilterDTO;
import com.wheres.api.place.application.dto.PlaceProfileResponseDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.review.application.dto.ReviewDTO;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.infrastructure.presenter.ReviewPresenter;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Locale;

@Component
public class PlacePresenter {

    private final ReviewPresenter reviewPresenter;
    private final StorageGateway storageGateway;
    private final FollowRepository followRepository;

    public PlacePresenter(StorageGateway storageGateway, ReviewPresenter reviewPresenter, FollowRepository followRepository) {
        this.storageGateway = storageGateway;
        this.reviewPresenter = reviewPresenter;
        this.followRepository = followRepository;
    }

    public PlaceProfileResponseDTO toPlaceProfileResponseDTO(Place place, boolean isFollowing, boolean isFavorite) {
        if (place == null) {
            return null;
        }
        String photoUrl = place.getPhotoUrl() != null ? place.getPhotoUrl() : null;
        String securePhotoUrl = photoUrl != null ? generateSecurePhotoUrl(photoUrl) : null;

        var profileDto = new ProfileDTO(
                place.getName(),
                place.getDescription(),
                securePhotoUrl
        );
        Locale currentUserLocale = LocaleContextHolder.getLocale();

        var filterDto = new PlaceFilterDTO(
                place.getPlaceFilter().isCommercial(),
                place.getPlaceFilter().isMobile(),
                place.getPlaceFilter().isNature(),
                place.getPlaceFilter().isResidence(),
                place.getPlaceFilter().isPublicSpace()
        );

        var reviewSummaryDto = reviewPresenter.toReviewSummaryDTO(place.getReviewSummary());
        // Do not expose detailed averageSpent in the public place profile to avoid large payloads
        if (reviewSummaryDto != null) {
            reviewSummaryDto = new com.wheres.api.review.application.dto.ReviewSummaryDTO(
                reviewSummaryDto.reviewsQuantity(),
                reviewSummaryDto.score(),
                reviewSummaryDto.recommendationPercentage(),
                null,
                reviewSummaryDto.priceRange(),
                reviewSummaryDto.priceRangeLabel(),
                reviewSummaryDto.ratingBreakdown(),
                reviewSummaryDto.priceRangeBreakdown()
            );
        }

        // Build address response DTO (uses effective address which may come from parent)
        Address effectiveAddress = place.getEffectiveAddress();
        var addressDto = buildAddressResponseDTO(effectiveAddress);

        // Build parent place DTO if exists
        var parentPlaceDto = buildParentPlaceDTO(place.getParentPlace());

        long followersCount = followRepository.countFollowers(TargetType.PLACE, place.getId());

        return new PlaceProfileResponseDTO(
            profileDto,
            place.getAliasName(),
            place.getAbout(),
            place.getCategoryName(currentUserLocale),
            effectiveAddress != null ? effectiveAddress.getDisplayAddressOrFallback() : null,
            addressDto,
            place.isOpen(),
            filterDto,
            new ContactInfoDTO(
                    place.getContactInfo() != null ? place.getContactInfo().getPhones() : java.util.List.of(),
                    place.getContactInfo() != null ? place.getContactInfo().getEmails() : java.util.List.of()
            ),
            place.getOpeningHours(),
            reviewSummaryDto,
            isFollowing,
            isFavorite,
            followersCount,
            parentPlaceDto,
            place.isAddressInherited()
        );
    }

    private ParentPlaceDTO buildParentPlaceDTO(Place parentPlace) {
        if (parentPlace == null) {
            return null;
        }
        Address parentAddress = parentPlace.getEffectiveAddress();
        return new ParentPlaceDTO(
                parentPlace.getAliasName(),
                parentPlace.getName(),
                parentAddress != null ? parentAddress.getDisplayAddressOrFallback() : null
        );
    }

    private AddressResponseDTO buildAddressResponseDTO(Address address) {
        if (address == null) {
            return null;
        }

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

    public ReviewDTO toReviewDTO(Review review) {
        return reviewPresenter.toReviewDTO(review);
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}
