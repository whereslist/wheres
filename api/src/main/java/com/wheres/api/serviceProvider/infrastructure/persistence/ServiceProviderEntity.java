package com.wheres.api.serviceProvider.infrastructure.persistence;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.category.infrastructure.persistence.CategoryEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.ContactInfoEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.ProfileEmbeddable;
import com.wheres.api.review.infrastructure.persistence.ReviewSummaryEmbeddable;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import java.util.UUID;

@Entity
@Table(name = "service_providers", indexes = {
        @Index(name = "idx_service_providers_owner", columnList = "owner_account_id", unique = true),
        @Index(name = "idx_service_providers_alias", columnList = "alias_id", unique = true)
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class ServiceProviderEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "owner_account_id", nullable = false, unique = true)
    @NotNull
    private UUID ownerAccountId;

    /**
     * The profile of the entity.
     * It contains the name, description, photo URL.
     */
    @Embedded
    @Valid
    private ProfileEmbeddable profile = new ProfileEmbeddable();

    /**
     * The alias of the entity.
     */
    @JoinColumn(name = "alias_id", nullable = false)
    @NotNull(message = "The alias cannot be null")
    @OneToOne(cascade = CascadeType.ALL, optional = false, fetch = FetchType.LAZY)
    private AliasEntity aliasEntity;

    @Column(name = "about", columnDefinition = "TEXT")
    private String about;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "service_provider_tags", joinColumns = @JoinColumn(name = "service_provider_id"))
    @Column(name = "tag", length = 100)
    @Size(max = 5)
    private List<String> tags = new ArrayList<>();

    @OneToMany(mappedBy = "serviceProvider", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<ServiceProviderPhotoEntity> gallery = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_info_id")
    private ContactInfoEntity contactInfo;

    @JoinColumn(name = "address_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private AddressEntity addressEntity;

    @JoinColumn(name = "category_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private CategoryEntity categoryEntity;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "price", column = @Column(name = "starting_price", precision = 12, scale = 2)),
        @AttributeOverride(name = "currency", column = @Column(name = "starting_price_currency", length = 3))
    })
    private PriceEmbeddable startingPrice;
    
    @Column(name = "experience_years")
    private Integer experienceYears;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "service_provider_languages", joinColumns = @JoinColumn(name = "service_provider_id"))
    @Column(name = "language", length = 50)
    private List<String> languages = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "service_provider_social_links", joinColumns = @JoinColumn(name = "service_provider_id"))
    @MapKeyColumn(name = "platform", length = 50)
    @Column(name = "url", length = 500)
    private Map<String, String> socialLinks = new LinkedHashMap<>();

    @Column(name = "availability_note", length = 300)
    private String availabilityNote;

    @Column(name = "response_time_note", length = 200)
    private String responseTimeNote;

    @Column(name = "verified")
    private Boolean verified = false;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Embedded
    private ReviewSummaryEmbeddable reviewSummary = new ReviewSummaryEmbeddable();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
