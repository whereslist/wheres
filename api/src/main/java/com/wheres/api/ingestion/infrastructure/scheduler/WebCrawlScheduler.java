package com.wheres.api.ingestion.infrastructure.scheduler;

import com.wheres.api.ingestion.application.usecase.BatchCrawlWebsitesUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class WebCrawlScheduler {

    private static final Logger logger = LoggerFactory.getLogger(WebCrawlScheduler.class);

    private final BatchCrawlWebsitesUseCase batchCrawlWebsitesUseCase;

    @Value("${webcrawl.enabled:false}")
    private boolean enabled;

    @Value("${webcrawl.batch-size:50}")
    private int batchSize;

    public WebCrawlScheduler(BatchCrawlWebsitesUseCase batchCrawlWebsitesUseCase) {
        this.batchCrawlWebsitesUseCase = batchCrawlWebsitesUseCase;
    }

    /**
     * Runs daily at 4 AM. Crawls a batch of place websites.
     * Only executes if webcrawl.enabled=true.
     */
    @Scheduled(cron = "${webcrawl.cron:0 0 4 * * *}")
    public void scheduledCrawl() {
        if (!enabled) {
            logger.debug("Web crawl scheduler is disabled");
            return;
        }

        logger.info("Scheduled web crawl starting, batch size: {}", batchSize);
        var result = batchCrawlWebsitesUseCase.execute(batchSize);
        logger.info("Scheduled web crawl complete: {}", result);
    }
}
