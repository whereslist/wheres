package com.wheres.api.ingestion.infrastructure.scheduler;

import com.wheres.api.ingestion.application.usecase.SyncEventbriteEventsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class EventbriteSyncScheduler {

    private static final Logger logger = LoggerFactory.getLogger(EventbriteSyncScheduler.class);

    private final SyncEventbriteEventsUseCase syncEventbriteEventsUseCase;

    @Value("${eventbrite.sync.enabled:false}")
    private boolean enabled;

    @Value("${eventbrite.sync.center-lat:0.0}")
    private double centerLat;

    @Value("${eventbrite.sync.center-lon:0.0}")
    private double centerLon;

    @Value("${eventbrite.sync.within:50km}")
    private String within;

    @Value("${eventbrite.sync.page-size:50}")
    private int pageSize;

    @Value("${eventbrite.sync.max-pages:5}")
    private int maxPages;

    public EventbriteSyncScheduler(SyncEventbriteEventsUseCase syncEventbriteEventsUseCase) {
        this.syncEventbriteEventsUseCase = syncEventbriteEventsUseCase;
    }

    @Scheduled(cron = "${eventbrite.sync.cron:0 0 5 * * *}")
    public void scheduledSync() {
        if (!enabled) {
            logger.debug("Eventbrite sync is disabled");
            return;
        }

        logger.info("Scheduled Eventbrite sync starting");
        var result = syncEventbriteEventsUseCase.execute(centerLat, centerLon, within, pageSize, maxPages);
        logger.info("Scheduled Eventbrite sync complete: {}", result);
    }
}
