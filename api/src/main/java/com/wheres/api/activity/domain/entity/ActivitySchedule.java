package com.wheres.api.activity.domain.entity;

import com.wheres.api.activity.domain.model.RecurrenceType;
import lombok.*;

import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class ActivitySchedule {

    private UUID id;
    private int dayOfWeek; // 1=Sun..7=Sat (Wheres convention)
    private LocalTime startTime;
    private LocalTime endTime;
    private RecurrenceType recurrenceType;
}
