package com.wheres.api.service.domain.entity;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.service.domain.model.ServiceMode;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "slug", "ownerAlias"})
public class Service {

    private UUID id;
    private String slug;
    private UUID ownerAccountId;
    private Alias ownerAlias;

    private String title;
    private String description;
    private String additionalInfo;

    private BigDecimal price;
    private String currency;

    private ServicePriceUnit priceUnit;
    private ServiceStatus status;

    private ServiceMode mode;

    private Place place;
    private Address address;

    private String contactPhone;
    private String contactEmail;

    private boolean showProvider;
    private boolean listedOnProfile;

    private List<String> photoUrls;

    private Instant createdAt;
    private Instant updatedAt;
    private Integer experienceYears;
    private Integer sessionDurationMinutes;
    private boolean negotiable;

    private String availabilityNote;
    private int availabilitySlotsBitmask;

    private Category category;

    private ReviewSummary reviewSummary = new ReviewSummary();

    public Service(
            UUID id,
            String slug,
            UUID ownerAccountId,
            Alias ownerAlias,
            String title,
            String description,
            String additionalInfo,
            BigDecimal price,
            String currency,
            ServicePriceUnit priceUnit,
            ServiceStatus status,
            ServiceMode mode,
            Place place,
            Address address,
            String contactPhone,
            String contactEmail,
            boolean showProvider,
            boolean listedOnProfile,
            List<String> photoUrls,
            Instant createdAt,
            Instant updatedAt,
            Integer experienceYears,
            Integer sessionDurationMinutes,
            boolean negotiable,
            String availabilityNote,
            int availabilitySlotsBitmask,
            Category category,
            ReviewSummary reviewSummary) {

        if (ownerAccountId == null) throw new IllegalArgumentException("ownerAccountId cannot be null");
        if (ownerAlias == null) throw new IllegalArgumentException("ownerAlias cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");

        this.id = id;
        this.slug = slug;
        this.ownerAccountId = ownerAccountId;
        this.ownerAlias = ownerAlias;
        this.title = title;
        this.description = description;
        this.additionalInfo = additionalInfo;
        this.price = price;
        this.currency = currency != null ? currency : "USD";
        this.priceUnit = priceUnit != null ? priceUnit : ServicePriceUnit.HOURLY;
        this.status = status != null ? status : ServiceStatus.ACTIVE;
        this.mode = mode != null ? mode : ServiceMode.ON_SITE;
        this.place = place;
        this.address = address;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.showProvider = showProvider;
        this.listedOnProfile = listedOnProfile;
        this.photoUrls = photoUrls != null ? photoUrls : List.of();
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt != null ? updatedAt : this.createdAt;
        this.experienceYears = experienceYears;
        this.sessionDurationMinutes = sessionDurationMinutes;
        this.negotiable = negotiable;
        this.availabilityNote = availabilityNote;
        this.availabilitySlotsBitmask = availabilitySlotsBitmask;
        this.category = category;
        this.reviewSummary = reviewSummary != null ? reviewSummary : new ReviewSummary();
    }

    public Map<AvailabilityDay, List<AvailabilityShift>> getAvailableSlots() {
        return AvailabilityDay.fromSlotsBitmask(this.availabilitySlotsBitmask);
    }

    public String getOwnerAliasName() {
        return ownerAlias != null ? ownerAlias.getAliasName() : null;
    }

    public AliasType getOwnerAliasType() {
        return ownerAlias != null ? ownerAlias.getAliasType() : null;
    }

    public String getPlaceName() {
        return place != null ? place.getName() : null;
    }

    public String getPlaceAliasName() {
        return place != null ? place.getAliasName() : null;
    }

    public String getAddressFormatted() {
        if (place != null) {
            Address eff = place.getEffectiveAddress();
            if (eff != null) return eff.getFormattedAddress();
        }
        return address != null ? address.getFormattedAddress() : null;
    }

    /**
     * Returns the effective address object (place address first, then direct address).
     */
    public Address getEffectiveAddress() {
        if (place != null) {
            Address eff = place.getEffectiveAddress();
            if (eff != null) return eff;
        }
        return address;
    }

    public Optional<Review> findReviewByPerson(Person person) {
        if (this.reviewSummary == null || this.reviewSummary.getReviews() == null) {
            return Optional.empty();
        }
        return this.reviewSummary.getReviews().stream()
                .filter(review -> review.getPerson().getId().equals(person.getId()))
                .findFirst();
    }

    public void addReview(Review review) {
        if (this.reviewSummary == null) {
            this.reviewSummary = new ReviewSummary();
        }
        this.reviewSummary.addReview(review);
    }

    public void removeReview(Review review) {
        if (this.reviewSummary == null) {
            return;
        }
        this.reviewSummary.removeReview(review);
    }

    public void updateReviewSummary() {
        if (this.reviewSummary != null) {
            this.reviewSummary.updateScore();
            this.reviewSummary.updateAverageSpent();
            this.reviewSummary.updatePriceRange();
        }
    }
}
