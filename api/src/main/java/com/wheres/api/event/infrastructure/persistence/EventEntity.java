package com.wheres.api.event.infrastructure.persistence;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.EventType;
import com.wheres.api.event.domain.model.VinculationMode;
import com.wheres.api.place.infrastructure.persistence.PlaceEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.ProfileEmbeddable;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * JPA Entity for Event.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "events", indexes = {
        @Index(name = "idx_events_start_date", columnList = "startDate"),
        @Index(name = "idx_events_status", columnList = "status"),
        @Index(name = "idx_events_owner", columnList = "owner_account_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class EventEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Embedded
    @Valid
    private ProfileEmbeddable profile = new ProfileEmbeddable();

    @JoinColumn(name = "alias_id", nullable = false)
    @NotNull(message = "The alias cannot be null")
    @OneToOne(cascade = CascadeType.ALL, optional = false, fetch = FetchType.LAZY)
    private AliasEntity aliasEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_alias_id")
    private AliasEntity ownerAlias;

    @Column(name = "owner_account_id", nullable = false)
    @NotNull(message = "The owner account ID cannot be null")
    private UUID ownerAccountId;

    @Column(name = "start_date", nullable = false)
    @NotNull(message = "The start date cannot be null")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "event_type", nullable = false)
    @NotNull(message = "The event type cannot be null")
    @Enumerated(EnumType.STRING)
    private EventType eventType;

    @Column(name = "status", nullable = false)
    @NotNull(message = "The status cannot be null")
    @Enumerated(EnumType.STRING)
    private EventStatus status = EventStatus.DRAFT;

    @Column(name = "capacity")
    private Integer capacity;

    @Column(name = "external_url")
    private String externalUrl;

    @Column(columnDefinition = "TEXT")
    private String about;

    /**
     * Whether the event should be listed on the public profile of its owner alias.
     * Defaults to true for newly created events so they appear on owner profile lists.
     */
    @Column(name = "listed_on_profile", nullable = false)
    private boolean listedOnProfile = true;

    @JoinColumn(name = "place_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private PlaceEntity placeEntity;

    @JoinColumn(name = "address_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private AddressEntity addressEntity;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "event_participants", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "account_id")
    private Set<UUID> confirmedParticipantsIds = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "event_tags", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "tag", length = 100)
    private List<String> tags = new ArrayList<>();

    @OneToMany(mappedBy = "eventEntity", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ScheduleItemEntity> scheduleItems = new ArrayList<>();

    // ── Hierarchy columns ─────────────────────────────────────────────────────

    /**
     * Alias name of the parent event. Null when this is a top-level event.
     * Stored as a plain string reference so the parent does not carry a list
     * of children in its own row (performance design decision).
     */
    @Column(name = "parent_alias_name")
    private String parentAliasName;

    /**
     * Whether the parent event has approved this child event's link.
     * Defaults to false; set to true automatically for OPEN mode parents.
     */
    @Column(name = "parent_approved", nullable = false)
    private boolean parentApproved = false;

    /**
     * Governs how incoming link requests from potential child events are handled.
     * Defaults to OPEN.
     */
    @Column(name = "vinculation_mode", nullable = false)
    @Enumerated(EnumType.STRING)
    private VinculationMode vinculationMode = VinculationMode.OPEN;
}
