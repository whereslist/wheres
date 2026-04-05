package com.wheres.api.ingestion.application.mapper;

import com.wheres.api.ingestion.application.dto.EventbriteEventDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Component
public class EventbriteToEventMapper {

    public String mapTitle(EventbriteEventDTO dto) {
        return dto.name() != null ? dto.name().text() : null;
    }

    public String mapDescription(EventbriteEventDTO dto) {
        return dto.description() != null ? dto.description().text() : null;
    }

    public LocalDateTime mapStartDate(EventbriteEventDTO dto) {
        return parseDateTime(dto.start());
    }

    public LocalDateTime mapEndDate(EventbriteEventDTO dto) {
        return parseDateTime(dto.end());
    }

    private LocalDateTime parseDateTime(EventbriteEventDTO.DateTimeField field) {
        if (field == null) {
            return null;
        }

        if (field.utc() != null && !field.utc().isBlank()) {
            return OffsetDateTime.parse(field.utc()).toLocalDateTime();
        }

        if (field.local() != null && !field.local().isBlank()) {
            try {
                return LocalDateTime.parse(field.local());
            } catch (Exception ignored) {
                return null;
            }
        }

        return null;
    }
}
