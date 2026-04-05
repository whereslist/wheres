package com.wheres.api.ingestion.application.dto;

import java.util.List;

public record EventbriteEventDTO(
        String id,
        Name name,
        Description description,
        String url,
        String status,
        Boolean onlineEvent,
        DateTimeField start,
        DateTimeField end,
        Venue venue
) {

    public record Name(String text) {}

    public record Description(String text) {}

    public record DateTimeField(String utc, String local, String timezone) {}

    public record Venue(
            String id,
            String name,
            VenueAddress address,
            Double latitude,
            Double longitude
    ) {}

    public record VenueAddress(
            String localizedAddressDisplay,
            String address1,
            String address2,
            String city,
            String region,
            String postalCode,
            String country
    ) {}

    public record SearchResponse(List<EventbriteEventDTO> events) {}
}
