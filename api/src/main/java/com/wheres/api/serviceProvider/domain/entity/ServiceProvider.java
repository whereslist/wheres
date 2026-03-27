package com.wheres.api.serviceProvider.domain.entity;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.shared.feature.domain.entity.Profile;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import java.util.Optional;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class ServiceProvider {
    private UUID id;
    private UUID ownerAccountId;
    private Profile profile;
    private Alias alias;
    private String about;

    @Builder.Default
    private List<String> tags = new ArrayList<>();

    // Não expor lista de entidades, apenas as URLs ordenadas
    @Builder.Default
    private List<String> galleryUrls = new ArrayList<>();

    private ContactInfo contactInfo;
    private Address address;
    private Category category;
    private PriceEmbeddable startingPrice;
    private Integer experienceYears;

    @Builder.Default
    private List<String> languages = new ArrayList<>();

    @Builder.Default
    private Map<String, String> socialLinks = new LinkedHashMap<>();

    private String availabilityNote;
    private String responseTimeNote;
    private Boolean verified;
    private Instant verifiedAt;

    @Builder.Default
    private ReviewSummary reviewSummary = new ReviewSummary();

    private Instant createdAt;
    private Instant updatedAt;

    public String getName() {
        return this.profile.getName();
    }

    public void setName(String name) {
        this.profile.setName(name);
    }

    public String getDescription() {
        return this.profile.getDescription();
    }

    public void setDescription(String description) {
        this.profile.setDescription(description);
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

    /**
     * Return the gallery URLs in the order they should be displayed. This method abstracts away the internal representation of the gallery and ensures that the URLs are returned in a consistent order based on the displayOrder of the ServiceProviderPhotoEntity. The actual gallery photos are managed as entities, but this method provides a simple way to get the URLs for use in the application without exposing the underlying entity structure.
     *
     * @return List of gallery URLs in the order they should be displayed.
     */
    public List<String> getGalleryUrls() {
        return galleryUrls != null ? galleryUrls : List.of();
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
        if (this.reviewSummary == null) return;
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
