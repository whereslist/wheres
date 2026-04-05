package com.wheres.api.activityDocument.application.listener;

import com.wheres.api.activity.domain.event.ActivityDeletedEvent;
import com.wheres.api.activity.domain.event.ActivitySavedEvent;
import com.wheres.api.activityDocument.application.usecase.DeleteActivityDocumentUseCase;
import com.wheres.api.activityDocument.application.usecase.IndexActivityUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ActivityEventListener {

    private static final Logger logger = LoggerFactory.getLogger(ActivityEventListener.class);

    private final IndexActivityUseCase indexActivityUseCase;
    private final DeleteActivityDocumentUseCase deleteActivityDocumentUseCase;

    public ActivityEventListener(IndexActivityUseCase indexActivityUseCase,
                                 DeleteActivityDocumentUseCase deleteActivityDocumentUseCase) {
        this.indexActivityUseCase = indexActivityUseCase;
        this.deleteActivityDocumentUseCase = deleteActivityDocumentUseCase;
    }

    @EventListener
    public void handleActivitySavedEvent(ActivitySavedEvent event) {
        try {
            indexActivityUseCase.execute(event.activity());
        } catch (Exception e) {
            logger.error("Failed to index activity {} to Elasticsearch: {}", event.activity().getId(), e.getMessage());
        }
    }

    @EventListener
    public void handleActivityDeletedEvent(ActivityDeletedEvent event) {
        try {
            deleteActivityDocumentUseCase.execute(event.activity().getId());
        } catch (Exception e) {
            logger.error("Failed to delete activity {} from Elasticsearch: {}", event.activity().getId(), e.getMessage());
        }
    }
}
