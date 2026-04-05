package com.wheres.api.place.domain.entity;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.city.domain.entity.City;
import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.openingHour.domain.entity.ClosedDay;
import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.openingHour.domain.entity.WeeklyOpeningHours;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.place.domain.model.PlaceFilter;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.shared.feature.domain.entity.Profile;
import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.timeZone.domain.entity.TimeZone;
import lombok.*;

import java.util.*;
import java.util.ArrayList;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class Place {
    private UUID id;
    private Profile profile;
    private Alias alias;
    private List<String> tags = new ArrayList<>();
    private PlaceOwner placeOwner;
    private Address address = new Address();
    private ContactInfo contactInfo = new ContactInfo();
    private Category category = new Category();
    private WeeklyOpeningHours weeklyOpeningHours = new WeeklyOpeningHours();
    private PlaceFilter placeFilter = new PlaceFilter();
    private ReviewSummary reviewSummary = new ReviewSummary();

    /** Optional long-form description written by the place owner (shown in the Info tab). */
    private String about;

    /** Null for user-created places; set for auto-imported data. */
    private DataSource dataSource;

    /** Website URL (populated from external data sources like Overture Maps). */
    private String websiteUrl;

    /**
     * Optional parent place (e.g., a food truck inside a mall, a store in a shopping center)
     */
    private Place parentPlace;

    public String getDescription() {
        return this.profile.getDescription();
    }

    public void setDescription(String description) {
        this.profile.setDescription(description);
    }

    public String getName() {
        return this.profile.getName();
    }

    public void setName(String name) {
        this.profile.setName(name);
    }

    public String getPhotoUrl() {
        return this.profile.getPhotoUrl();
    }

    public void setPhotoUrl(String photoUrl) {
        this.profile.setPhotoUrl(photoUrl);
    }

    public String getAliasName() {
        return this.alias.getAliasName();
    }

    public void setAliasName(String aliasName) {
        this.alias.setAliasName(aliasName);
    }

    public UUID getPlaceOwnerAccountId() {
        return this.placeOwner.getAccount().getId();
    }

    public UUID getCategoryId() {
        return category.getId();
    }

    public String getCategoryName(Locale locale) {
        return category.getName(locale);
    }

    public boolean isOpen() {
        return Optional.ofNullable(this.getAddress())
                .map(Address::getStreet)
                .map(Street::getCity)
                .map(City::getTimeZone)
                .map(TimeZone::getTimeZone)
                .map(timeZone -> weeklyOpeningHours.isOpen(timeZone))
                .orElse(false);
    }

    public Map<Integer, List<OpeningHour>> getOpeningHours() {
        return this.weeklyOpeningHours.groupByDay();
    }

    public void addOpeningHour(int dayOfWeek, OpeningHour openingHour) {
        this.weeklyOpeningHours.addOpeningHour(dayOfWeek, openingHour);
    }

    public void removeOpeningHour(int dayOfWeek, OpeningHour openingHour) {
        this.weeklyOpeningHours.removeOpeningHour(dayOfWeek, openingHour);
    }

    public void addClosedDay(ClosedDay closedDay) {
        this.weeklyOpeningHours.addClosedDay(closedDay);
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

    /**
     * Gets the effective address - either from this place or inherited from parent.
     * @return the address from this place, or from parent place if this place has no address
     */
    public Address getEffectiveAddress() {
        if (this.address != null && this.address.getId() != null) {
            return this.address;
        }
        if (this.parentPlace != null) {
            return this.parentPlace.getEffectiveAddress();
        }
        return this.address;
    }

    /**
     * Checks if this place has its own address or inherits from parent.
     * @return true if the address is inherited from parent
     */
    public boolean isAddressInherited() {
        return (this.address == null || this.address.getId() == null) && this.parentPlace != null;
    }

    /**
     * Gets the parent place alias name if exists.
     * @return the parent place alias name or null
     */
    public String getParentPlaceAliasName() {
        return parentPlace != null ? parentPlace.getAliasName() : null;
    }

    /**
     * Gets the parent place name if exists.
     * @return the parent place name or null
     */
    public String getParentPlaceName() {
        return parentPlace != null ? parentPlace.getName() : null;
    }
}
