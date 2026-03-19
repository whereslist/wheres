package com.wheres.api.neighborhoodAlert.application.usecase;

import com.wheres.api.neighborhoodAlert.domain.model.AlertStatus;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ExpireNeighborhoodAlertsUseCase {

    private static final Logger log = LoggerFactory.getLogger(ExpireNeighborhoodAlertsUseCase.class);

    private final SpringDataNeighborhoodAlertRepository repository;

    public ExpireNeighborhoodAlertsUseCase(SpringDataNeighborhoodAlertRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedDelay = 15 * 60 * 1000) // every 15 minutes
    @Transactional
    public void execute() {
        int expired = repository.expireOlderThan(Instant.now(), AlertStatus.EXPIRED);
        if (expired > 0) {
            log.info("Expired {} neighborhood alert(s)", expired);
        }
    }
}
