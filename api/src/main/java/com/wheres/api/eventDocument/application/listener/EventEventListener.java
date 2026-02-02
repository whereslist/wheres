package com.wheres.api.eventDocument.application.listener;

import com.wheres.api.event.domain.event.EventDeletedEvent;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.eventDocument.application.usecase.DeleteEventDocumentUseCase;
import com.wheres.api.eventDocument.application.usecase.IndexEventUseCase;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EventEventListener {

    private final IndexEventUseCase indexEventUseCase;
    private final DeleteEventDocumentUseCase deleteEventDocumentUseCase;

    public EventEventListener(IndexEventUseCase indexEventUseCase,
                              DeleteEventDocumentUseCase deleteEventDocumentUseCase) {
        this.indexEventUseCase = indexEventUseCase;
        this.deleteEventDocumentUseCase = deleteEventDocumentUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEventSavedEvent(EventSavedEvent event) {
        indexEventUseCase.execute(event.event());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEventDeletedEvent(EventDeletedEvent event) {
        deleteEventDocumentUseCase.execute(event.event().getId());
    }
}
