package com.wheres.api.event.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "event_schedule_items")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id", "name"})
public class ScheduleItemEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "start_date_time")
    private LocalDateTime startDateTime;

    @Column(name = "end_date_time")
    private LocalDateTime endDateTime;

    @Column(name = "order_index")
    private Integer orderIndex;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private EventEntity eventEntity;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "event_schedule_item_participants",
            joinColumns = @JoinColumn(name = "schedule_item_id")
    )
    @OrderColumn(name = "participant_order")
    private List<ScheduleItemParticipantEmbeddable> participants = new ArrayList<>();

    // ── Hierarchy / location columns ──────────────────────────────────────────

    /**
     * Alias name of the child event this item links to.
     * Null for plain text schedule items (activities, performances, etc.).
     * The presenter resolves the alias at read time to populate the response DTO.
     */
    @Column(name = "child_event_alias_name")
    private String childEventAliasName;

    /**
     * Optional free-text location label specific to this schedule item.
     * Useful for itinerant events where each item happens at a different place.
     */
    @Column(name = "location_name")
    private String locationName;

    /** Timestamp when this item was created/published. Used for feed ordering. */
    @Column(name = "created_at")
    private Instant createdAt;
}
