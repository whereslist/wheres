package com.wheres.api.agenda.domain.entity;

import com.wheres.api.agenda.domain.model.AgendaItemType;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "type", "accountId"})
public class AgendaItem {

    private UUID id;
    private UUID accountId;
    private AgendaItemType type;

    /** Alias of the Wheres place. Populated only when type = PLATFORM_PLACE. */
    private String linkedPlaceAliasName;

    /** Free-form title for the item. Populated only when type = EXTERNAL. */
    private String title;

    private LocalDate scheduledDate;
    private LocalTime scheduledStartTime;
    private LocalTime scheduledEndTime;

    /** Free-form location name. Populated only when type = EXTERNAL. */
    private String locationName;

    private String notes;
    private Instant createdAt;

    public AgendaItem(
            UUID id,
            UUID accountId,
            AgendaItemType type,
            String linkedPlaceAliasName,
            String title,
            LocalDate scheduledDate,
            LocalTime scheduledStartTime,
            LocalTime scheduledEndTime,
            String locationName,
            String notes,
            Instant createdAt) {

        if (accountId == null) throw new IllegalArgumentException("accountId cannot be null");
        if (type == null) throw new IllegalArgumentException("type cannot be null");
        if (scheduledDate == null) throw new IllegalArgumentException("scheduledDate cannot be null");

        this.id = id;
        this.accountId = accountId;
        this.type = type;
        this.linkedPlaceAliasName = linkedPlaceAliasName;
        this.title = title;
        this.scheduledDate = scheduledDate;
        this.scheduledStartTime = scheduledStartTime;
        this.scheduledEndTime = scheduledEndTime;
        this.locationName = locationName;
        this.notes = notes;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }
}
