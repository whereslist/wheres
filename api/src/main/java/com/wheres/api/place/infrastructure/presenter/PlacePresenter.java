package com.wheres.api.place.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.place.application.dto.PlaceFilterDTO;
import com.wheres.api.place.application.dto.PlaceProfileResponseDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.review.application.dto.ReviewDTO;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.infrastructure.presenter.ReviewPresenter;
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

    public PlaceProfileResponseDTO toPlaceProfileResponseDTO(Place place, boolean isFollowing) {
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

        // Build address response DTO
        var addressDto = buildAddressResponseDTO(place);

        long followersCount = followRepository.countFollowers(TargetType.PLACE, place.getId());

        return new PlaceProfileResponseDTO(
                profileDto,
                place.getAliasName(),
                place.getCategoryName(currentUserLocale),
                place.getAddress() != null ? place.getAddress().getFormattedAddress() : null,
                addressDto,
                place.isOpen(),
                filterDto,
                place.getOpeningHours(),
                reviewSummaryDto,
                isFollowing,
                followersCount
        );
    }

    private AddressResponseDTO buildAddressResponseDTO(Place place) {
        var address = place.getAddress();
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
                address.getFormattedAddress(),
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