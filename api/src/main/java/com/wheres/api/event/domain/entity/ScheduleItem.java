package com.wheres.api.event.domain.entity;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id", "name"})
public class ScheduleItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private UUID id;
    private String name;
    private String description;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private Integer orderIndex;
    private List<ScheduleParticipant> participants = new ArrayList<>();

    // ── Hierarchy / location fields ───────────────────────────────────────────

    /**
     * Alias name of a child event linked to this schedule item.
     * When set, the presenter resolves the child event and enriches this item
     * with the child event's name, photo and address.
     * Null for plain text schedule items.
     */
    private String childEventAliasName;

    /**
     * Optional free-text location label for this specific schedule item.
     * Useful for itinerant events (e.g., "Sambódromo, Setor 7").
     * Displayed alongside or instead of the parent event's main address.
     */
    private String locationName;

    /** When this schedule item was created/last updated. Used for feed ordering. */
    private Instant createdAt;
}
