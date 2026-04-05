package com.wheres.api.search.domain.entity;

public record SearchAvailabilityRule(
        String dayOfWeek,
        String startTime,
        String endTime
) {}
