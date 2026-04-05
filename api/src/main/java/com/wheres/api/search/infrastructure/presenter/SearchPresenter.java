package com.wheres.api.search.infrastructure.presenter;

import com.wheres.api.search.application.dto.GeneralResponseDTO;
import com.wheres.api.search.application.dto.PlaceDocumentResponseDTO;
import com.wheres.api.search.application.dto.SearchGeneralResponseDTO;
import com.wheres.api.search.application.dto.SearchPlacesResponseDTO;
import com.wheres.api.search.application.dto.SearchEventsResponseDTO;
import com.wheres.api.search.application.dto.EventDocumentResponseDTO;
import com.wheres.api.search.domain.entity.SearchAvailabilityRule;
import com.wheres.api.search.domain.entity.SearchEventResult;
import com.wheres.api.search.domain.entity.SearchPlaceResult;
import com.wheres.api.search.domain.entity.SearchPlacesResults;
import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.entity.SearchResults;
import com.wheres.api.search.domain.entity.SearchEventsResults;
import com.wheres.api.shared.feature.application.dto.PublicAvailabilityRuleDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class SearchPresenter {

    private final StorageGateway storageGateway;
    private static final Duration URL_VALIDITY_DURATION = Duration.ofMinutes(10);

    public SearchPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public SearchGeneralResponseDTO toGeneralDTO(SearchResults searchResults) {
        List<GeneralResponseDTO> presentableResults = searchResults.results()
                .stream()
                .map(this::toGeneralDocumentDTO)
                .toList();

        return new SearchGeneralResponseDTO(presentableResults, searchResults.totalHits(), searchResults.featured());
    }

    private GeneralResponseDTO toGeneralDocumentDTO(SearchResult result) {
        String securePhotoUrl = generateSecurePhotoUrl(result.photoUrl());

        // Check if this is a service provider result (must come first — has rating like place)
        if ("service_provider".equals(result.type())) {
            return GeneralResponseDTO.forServiceProvider(
                    result.aliasName(),
                    securePhotoUrl,
                    result.name(),
                    result.description(),
                    result.rating(),
                    result.category(),
                    result.price(),
                    result.currency(),
                    result.reviewsCount(),
                    result.tags(),
                    result.availabilityNote()
            );
        }

        // Check if this is a service result
        if ("service".equals(result.type()) || result.priceUnit() != null || result.serviceStatus() != null || result.serviceMode() != null) {
            return GeneralResponseDTO.forService(
                    result.type(),
                    result.slug(),
                    securePhotoUrl,
                    result.name(),
                    result.description(),
                    result.address(),
                    result.price(),
                    result.currency(),
                    result.priceUnit(),
                    result.serviceStatus(),
                    result.serviceMode(),
                    result.rating(),
                    toPublicAvailabilityRules(result.availabilityRules())
            );
        }

        // Check if this is a product result (must come before place — products may have address/locationLabel set)
        if ("product".equals(result.type()) || result.condition() != null || result.productStatus() != null) {
            return GeneralResponseDTO.forProduct(
                    result.type(),
                    result.slug(),
                    securePhotoUrl,
                    result.name(),
                    result.description(),
                    result.address(),
                    result.price(),
                    result.currency(),
                    result.condition(),
                    result.productStatus(),
                    result.productCategory(),
                    result.productType(),
                    result.productPriceUnit(),
                    result.bedrooms(),
                    result.areaM2(),
                    result.vehicleYear(),
                    result.mileageKm(),
                    result.bathrooms(),
                    result.petFriendly(),
                    result.furnished(),
                    result.parkingSpots()
            );
        }

        // Check if this is an announcement result (must come before place — announcements have address set)
        if ("announcement".equals(result.type()) || result.announcementType() != null || result.announcementStatus() != null) {
            return GeneralResponseDTO.forAnnouncement(
                    result.type(),
                    result.slug(),
                    securePhotoUrl,
                    result.name(),
                    result.description(),
                    result.address(),
                    result.announcementType(),
                    result.announcementStatus(),
                    result.announcementExpiresAt(),
                    result.announcementCreatedAt()
            );
        }

        // Check if this is an activity result (must come before place/event heuristics)
        if ("activity".equals(result.type())) {
            return GeneralResponseDTO.forActivity(
                    result.slug(),
                    securePhotoUrl,
                    result.name(),
                    result.description(),
                    result.startDate(),
                    result.placeName(),
                    result.address(),
                    result.tags()
            );
        }

        // Check if this is a place result (has category or address)
        if (result.category() != null || result.address() != null || result.isOpen() != null
            || result.rating() != null || result.priceRange() != null || "place".equals(result.type())) {
            return GeneralResponseDTO.forPlace(
                    result.type(),
                    result.aliasName(),
                    securePhotoUrl,
                    result.name(),
                    result.description(),
                    result.category(),
                    result.address(),
                    result.isOpen(),
                    result.rating(),
                    result.priceRange(),
                    result.followerCount(),
                    result.isCommercial(),
                    result.isNature(),
                    result.isPublicSpace(),
                    result.isMobile(),
                    result.isResidence(),
                    result.tags()
            );
        }

        // Check if this is an event result (has startDate or placeName)
        if (result.startDate() != null || result.placeName() != null || "event".equals(result.type())) {
            return GeneralResponseDTO.forEvent(
                    result.type(),
                    result.aliasName(),
                    securePhotoUrl,
                    result.name(),
                    result.description(),
                    result.startDate(),
                    result.eventType(),
                    result.placeName(),
                    result.isHappening(),
                    result.followerCount(),
                    result.tags()
            );
        }

        // Check if this is a person result (has followerCount/followingCount or type is persons)
        if (result.followerCount() != null || result.followingCount() != null || "person".equals(result.type())) {
            return GeneralResponseDTO.forPerson(
                    result.type(),
                    result.aliasName(),
                    securePhotoUrl,
                    result.name(),
                    result.description(),
                    result.followerCount(),
                    result.followingCount()
            );
        }

        // Default: return base fields only
        return new GeneralResponseDTO(
                result.type(),
                result.aliasName(),
                result.slug(),
                securePhotoUrl,
                result.name(),
                result.description()
        );
    }

    public SearchPlacesResponseDTO toPlacesDTO(SearchPlacesResults results) {
        List<PlaceDocumentResponseDTO> presentableResults = results.results()
                .stream()
                .map(this::toPlaceDocumentDTO)
                .toList();
        return new SearchPlacesResponseDTO(presentableResults, results.totalHits());
    }

    private PlaceDocumentResponseDTO toPlaceDocumentDTO(SearchPlaceResult result) {
        return new PlaceDocumentResponseDTO(
                result.aliasName(),
                result.name(),
                result.address(),
                generateSecurePhotoUrl(result.photoUrl())
        );
    }

    public SearchEventsResponseDTO toEventsDTO(SearchEventsResults results) {
        List<EventDocumentResponseDTO> presentableResults = results.results()
                .stream()
                .map(this::toEventDocumentDTO)
                .toList();
        return new SearchEventsResponseDTO(presentableResults, results.totalHits());
    }

    private EventDocumentResponseDTO toEventDocumentDTO(SearchEventResult result) {
        return new EventDocumentResponseDTO(
                result.aliasName(),
                result.name(),
                result.address(),
                generateSecurePhotoUrl(result.photoUrl())
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        if (photoPath == null || photoPath.isBlank()) {
            return null;
        }
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            return photoPath;
        }
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                URL_VALIDITY_DURATION
        );
    }

    private List<PublicAvailabilityRuleDTO> toPublicAvailabilityRules(List<SearchAvailabilityRule> rules) {
        if (rules == null || rules.isEmpty()) {
            return null;
        }
        return rules.stream()
                .map(rule -> new PublicAvailabilityRuleDTO(rule.dayOfWeek(), rule.startTime(), rule.endTime()))
                .toList();
    }
}
