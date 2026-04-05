package com.wheres.api.ingestion.infrastructure.scheduler;

import com.wheres.api.ingestion.application.usecase.ImportOvertureDataUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Runs the Overture Maps import on a configurable schedule.
 * Disabled by default — set overture.import.enabled=true and provide file path.
 */
@Component
public class OvertureImportScheduler {

    private static final Logger logger = LoggerFactory.getLogger(OvertureImportScheduler.class);

    private final ImportOvertureDataUseCase importOvertureDataUseCase;

    @Value("${overture.import.enabled:false}")
    private boolean enabled;

    @Value("${overture.import.file-path:}")
    private String filePath;

    @Value("${overture.import.min-lat:-90}")
    private double minLat;

    @Value("${overture.import.max-lat:90}")
    private double maxLat;

    @Value("${overture.import.min-lon:-180}")
    private double minLon;

    @Value("${overture.import.max-lon:180}")
    private double maxLon;

    public OvertureImportScheduler(ImportOvertureDataUseCase importOvertureDataUseCase) {
        this.importOvertureDataUseCase = importOvertureDataUseCase;
    }

    /**
     * Runs monthly on the 1st at 3 AM.
     * Only executes if overture.import.enabled=true.
     */
    @Scheduled(cron = "${overture.import.cron:0 0 3 1 * *}")
    public void scheduledImport() {
        if (!enabled || filePath == null || filePath.isBlank()) {
            logger.debug("Overture import is disabled or file path not configured");
            return;
        }

        logger.info("Scheduled Overture import starting...");
        var result = importOvertureDataUseCase.execute(filePath, minLat, maxLat, minLon, maxLon);
        logger.info("Scheduled Overture import complete: {}", result);
    }
}
