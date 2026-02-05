package com.wheres.api.eventDocument.application.listener;

import com.wheres.api.event.domain.event.EventDeletedEvent;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.eventDocument.application.usecase.DeleteEventDocumentUseCase;
import com.wheres.api.eventDocument.application.usecase.IndexEventUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EventEventListener {

    private static final Logger logger = LoggerFactory.getLogger(EventEventListener.class);

    private final IndexEventUseCase indexEventUseCase;
    private final DeleteEventDocumentUseCase deleteEventDocumentUseCase;

    public EventEventListener(IndexEventUseCase indexEventUseCase,
                              DeleteEventDocumentUseCase deleteEventDocumentUseCase) {
        this.indexEventUseCase = indexEventUseCase;
        this.deleteEventDocumentUseCase = deleteEventDocumentUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEventSavedEvent(EventSavedEvent event) {
        try {
            indexEventUseCase.execute(event.event());
        } catch (Exception e) {
            logger.error("Failed to index event {} to Elasticsearch: {}", event.event().getId(), e.getMessage());
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEventDeletedEvent(EventDeletedEvent event) {
        try {
            deleteEventDocumentUseCase.execute(event.event().getId());
        } catch (Exception e) {
            logger.error("Failed to delete event {} from Elasticsearch: {}", event.event().getId(), e.getMessage());
        }
    }
}
