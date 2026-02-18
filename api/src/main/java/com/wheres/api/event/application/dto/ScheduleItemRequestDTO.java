package com.wheres.api.event.application.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Request DTO for creating or updating a schedule item.
 *
 * <p>To create a plain text item, leave {@code childEventAliasName} null.
 * To link an existing child event, set {@code childEventAliasName} to the
 * sub-event's alias; the presenter will resolve and display the child event's
 * details automatically.</p>
 */
public record ScheduleItemRequestDTO(
        String name,
        String description,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        Integer orderIndex,
        List<ScheduleParticipantRequestDTO> participants,

        /** Alias of a child event to link to this schedule slot. Null for plain text items. */
        String childEventAliasName,

        /** Optional free-text location label for this specific schedule item. */
        String locationName
) {}
