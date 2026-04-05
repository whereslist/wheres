package com.wheres.api.ingestion.application.gateway;

import com.wheres.api.ingestion.application.dto.EventbriteEventDTO;

import java.util.List;

public interface EventbriteGateway {

    List<EventbriteEventDTO> findUpcomingEvents(
            double latitude,
            double longitude,
            String within,
            int page,
            int pageSize
    );
}
