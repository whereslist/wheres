package com.wheres.api.communityAlert.application.usecase;

import com.wheres.api.communityAlert.domain.model.AlertStatus;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ExpireCommunityAlertsUseCase {

    private static final Logger log = LoggerFactory.getLogger(ExpireCommunityAlertsUseCase.class);

    private final SpringDataCommunityAlertRepository repository;

    public ExpireCommunityAlertsUseCase(SpringDataCommunityAlertRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedDelay = 15 * 60 * 1000) // every 15 minutes
    @Transactional
    public void execute() {
        int expired = repository.expireOlderThan(Instant.now(), AlertStatus.EXPIRED);
        if (expired > 0) {
            log.info("Expired {} community alert(s)", expired);
        }
    }
}
