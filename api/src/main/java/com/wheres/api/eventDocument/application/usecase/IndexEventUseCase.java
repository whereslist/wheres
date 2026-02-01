package com.wheres.api.eventDocument.application.usecase;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.eventDocument.domain.repository.EventDocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexEventUseCase {

    private final EventDocumentRepository eventDocumentRepository;

    public IndexEventUseCase(EventDocumentRepository eventDocumentRepository) {
        this.eventDocumentRepository = eventDocumentRepository;
    }

    public void execute(Event event) {
        eventDocumentRepository.save(event);
    }
}
