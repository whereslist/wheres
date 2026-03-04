package com.wheres.api.announcementDocument.application.listener;

import com.wheres.api.announcement.domain.event.AnnouncementSavedEvent;
import com.wheres.api.announcementDocument.application.usecase.IndexAnnouncementUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AnnouncementEventListener {

    private static final Logger logger = LoggerFactory.getLogger(AnnouncementEventListener.class);

    private final IndexAnnouncementUseCase indexAnnouncementUseCase;

    public AnnouncementEventListener(IndexAnnouncementUseCase indexAnnouncementUseCase) {
        this.indexAnnouncementUseCase = indexAnnouncementUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAnnouncementSavedEvent(AnnouncementSavedEvent event) {
        try {
            indexAnnouncementUseCase.execute(event.announcement());
        } catch (Exception e) {
            logger.error("Failed to index announcement {} to Elasticsearch: {}", event.announcement().getId(), e.getMessage());
        }
    }
}
