package com.wheres.api.event.infrastructure.persistence;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.EventType;
import com.wheres.api.place.infrastructure.persistence.PlaceEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.ProfileEmbeddable;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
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
    @OneToOne(cascade = CascadeType.ALL, optional = false)
    private AliasEntity aliasEntity;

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

    @JoinColumn(name = "place_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private PlaceEntity placeEntity;

    @JoinColumn(name = "address_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private AddressEntity addressEntity;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "event_participants", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "account_id")
    private Set<UUID> confirmedParticipantsIds = new HashSet<>();

    @OneToMany(mappedBy = "eventEntity", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private java.util.List<ScheduleItemEntity> scheduleItems = new java.util.ArrayList<>();
}
