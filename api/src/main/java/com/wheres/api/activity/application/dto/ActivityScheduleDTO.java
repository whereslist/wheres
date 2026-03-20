package com.wheres.api.activity.application.dto;

import com.wheres.api.activity.domain.model.RecurrenceType;

import java.time.LocalTime;

public record ActivityScheduleDTO(
        int dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        RecurrenceType recurrenceType
) {}
