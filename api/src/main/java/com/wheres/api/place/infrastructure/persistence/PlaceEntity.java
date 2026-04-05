package com.wheres.api.place.infrastructure.persistence;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.category.infrastructure.persistence.CategoryEntity;
import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.openingHour.infrastructure.persistence.WeeklyOpeningHoursEmbeddable;
import com.wheres.api.placeOwner.infrastructure.persistence.PlaceOwnerEntity;
import com.wheres.api.review.infrastructure.persistence.ReviewSummaryEmbeddable;
import com.wheres.api.shared.feature.infrastructure.persistence.ContactInfoEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.ProfileEmbeddable;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a place, which can be a commercial, non-commercial, mobile, nature, a public space and a residence.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "places", indexes = @Index(name = "idx_places_name", columnList = "name"))
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class PlaceEntity implements Serializable {

    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = -8713574154798481798L;

    /**
     * The unique identifier of the entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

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

    /**
     * The category of the place.
     */
    @JoinColumn(name = "category_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull(message = "The category cannot be null")
    @Valid
    private CategoryEntity categoryEntity;

    /**
     * (Optional) The place owner of the place.
     */
    @JoinColumn(name = "place_owner_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private PlaceOwnerEntity placeOwnerEntity;

    /**
     * (Optional) The address of the place.
     */
    @JoinColumn(name = "address_id")
    @OneToOne(fetch = FetchType.LAZY)
    @Valid
    private AddressEntity addressEntity;

    /**
     * (Optional) Contact information of the place.
     */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_info_id")
    private ContactInfoEntity contactInfo;

    /**
     * (Optional) Long-form description written by the place owner (shown in the Info tab).
     */
    @Column(columnDefinition = "TEXT")
    private String about;

    /**
     * Null for user-created places; set for auto-imported data (e.g. OVERTURE, GOOGLE_PLACES).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "data_source")
    private DataSource dataSource;

    /**
     * (Optional) Website URL, typically populated from external data sources.
     */
    @Column(length = 2048)
    private String websiteUrl;

    /**
     * (Optional) The information of the place.
     */
    @AttributeOverrides({
            @AttributeOverride(
                    name = "closedDayEntities",
                    column = @Column(name = "place_id")
            )
    })
    @Embedded
    @Valid
    private WeeklyOpeningHoursEmbeddable weeklyOpeningHours = new WeeklyOpeningHoursEmbeddable();

    /**
     * (Optional) The filter of the place, such as status of functioning.
     */
    @Embedded
    @Valid
    private PlaceFilterEmbeddable placeFilter = new PlaceFilterEmbeddable();

    /**
     * (Optional) The evaluation summary of the place, such as average score and price range.
     */
    @Embedded
    @Valid
    private ReviewSummaryEmbeddable reviewSummary = new ReviewSummaryEmbeddable();

    /**
     * (Optional) Free-text highlights written by the place owner (max 5 tags).
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "place_tags", joinColumns = @JoinColumn(name = "place_id"))
    @Column(name = "tag", length = 100)
    private List<String> tags = new ArrayList<>();

    /**
     * (Optional) The parent place of this place.
     * Used for hierarchical relationships (e.g., a store inside a mall, a food truck in a parking lot).
     */
    @JoinColumn(name = "parent_place_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private PlaceEntity parentPlaceEntity;

}