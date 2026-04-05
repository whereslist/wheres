package com.wheres.api.ingestion.infrastructure.gateway;

import com.wheres.api.ingestion.application.dto.EventbriteEventDTO;
import com.wheres.api.ingestion.application.gateway.EventbriteGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;

@Component
public class EventbriteApiClient implements EventbriteGateway {

    private static final Logger logger = LoggerFactory.getLogger(EventbriteApiClient.class);

    private final WebClient webClient;
    private final boolean enabled;

    public EventbriteApiClient(
            WebClient.Builder webClientBuilder,
            @Value("${eventbrite.api.url:https://www.eventbriteapi.com/v3}") String baseUrl,
            @Value("${eventbrite.api.token:}") String token,
            @Value("${eventbrite.sync.enabled:false}") boolean enabled
    ) {
        this.enabled = enabled && token != null && !token.isBlank();
        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + (token != null ? token : ""))
                .build();
    }

    @Override
    public List<EventbriteEventDTO> findUpcomingEvents(
            double latitude,
            double longitude,
            String within,
            int page,
            int pageSize
    ) {
        if (!enabled) {
            logger.debug("Eventbrite sync is disabled or token is missing");
            return Collections.emptyList();
        }

        try {
            EventbriteEventDTO.SearchResponse response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/events/search/")
                            .queryParam("location.latitude", latitude)
                            .queryParam("location.longitude", longitude)
                            .queryParam("location.within", within)
                            .queryParam("expand", "venue")
                            .queryParam("sort_by", "date")
                            .queryParam("status", "live")
                            .queryParam("page", page)
                            .queryParam("page_size", pageSize)
                            .build())
                    .retrieve()
                    .bodyToMono(EventbriteEventDTO.SearchResponse.class)
                    .block();

            if (response == null || response.events() == null) {
                return Collections.emptyList();
            }
            return response.events();
        } catch (Exception e) {
            logger.warn("Failed to fetch Eventbrite events page {}: {}", page, e.getMessage());
            return Collections.emptyList();
        }
    }
}
