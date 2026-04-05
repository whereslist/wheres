package com.wheres.api.serviceDocument.domain.entity;

public record ServiceDocumentAvailabilityRule(
        String dayOfWeek,
        String startTime,
        String endTime
) {}
