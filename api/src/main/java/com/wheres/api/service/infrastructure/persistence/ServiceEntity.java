package com.wheres.api.service.infrastructure.persistence;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.category.infrastructure.persistence.CategoryEntity;
import com.wheres.api.place.infrastructure.persistence.PlaceEntity;
import com.wheres.api.service.domain.model.ServiceMode;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.review.infrastructure.persistence.ReviewSummaryEmbeddable;
import com.wheres.api.shared.feature.infrastructure.persistence.ContactInfoEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "services", indexes = {
        @Index(name = "idx_services_slug", columnList = "slug"),
        @Index(name = "idx_services_owner_account", columnList = "owner_account_id"),
        @Index(name = "idx_services_owner_alias", columnList = "owner_alias_id"),
        @Index(name = "idx_services_category", columnList = "category_id"),
        @Index(name = "idx_services_active_listing", columnList = "listed_on_profile, status, created_at")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 300)
    private String slug;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_alias_id", nullable = false)
    private AliasEntity ownerAlias;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "additional_info", columnDefinition = "TEXT")
    private String additionalInfo;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "price", column = @Column(name = "price", precision = 12, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "currency", length = 3))
    })
    private PriceEmbeddable price;

    @Enumerated(EnumType.STRING)
    @Column(name = "price_unit", nullable = false, length = 15)
    private ServicePriceUnit priceUnit = ServicePriceUnit.HOURLY;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ServiceStatus status = ServiceStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode", length = 10)
    private ServiceMode mode;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;


    @Column(name = "session_duration_minutes")
    private Integer sessionDurationMinutes;

    @Column(name = "negotiable", nullable = false)
    private boolean negotiable = false;

    @Column(name = "availability_note", length = 255)
    private String availabilityNote;

    @Column(name = "availability_slots_bitmask", nullable = false)
    private int availabilitySlotsBitmask = 0;

    @JoinColumn(name = "place_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private PlaceEntity placeEntity;

    @JoinColumn(name = "address_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private AddressEntity addressEntity;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_info_id")
    private ContactInfoEntity contactInfo;

    @Column(name = "show_provider", nullable = false)
    private boolean showProvider;

    @Column(name = "listed_on_profile", nullable = false)
    private boolean listedOnProfile;

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<ServicePhotoEntity> photos = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private CategoryEntity categoryEntity;

    @Embedded
    private ReviewSummaryEmbeddable reviewSummary = new ReviewSummaryEmbeddable();
}
