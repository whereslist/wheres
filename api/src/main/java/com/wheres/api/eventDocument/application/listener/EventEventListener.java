package com.wheres.api.eventDocument.application.listener;

import com.wheres.api.event.domain.event.EventDeletedEvent;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.eventDocument.application.usecase.DeleteEventDocumentUseCase;
import com.wheres.api.eventDocument.application.usecase.IndexEventUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EventEventListener {

    private final IndexEventUseCase indexEventUseCase;
    private final DeleteEventDocumentUseCase deleteEventDocumentUseCase;

    public EventEventListener(IndexEventUseCase indexEventUseCase,
                              DeleteEventDocumentUseCase deleteEventDocumentUseCase) {
        this.indexEventUseCase = indexEventUseCase;
        this.deleteEventDocumentUseCase = deleteEventDocumentUseCase;
    }

    @EventListener
    public void handleEventSavedEvent(EventSavedEvent event) {
        indexEventUseCase.execute(event.event());
    }

    @EventListener
    public void handleEventDeletedEvent(EventDeletedEvent event) {
        deleteEventDocumentUseCase.execute(event.event().getId());
    }
}
