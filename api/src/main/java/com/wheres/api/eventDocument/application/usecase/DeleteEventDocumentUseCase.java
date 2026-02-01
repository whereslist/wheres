package com.wheres.api.eventDocument.application.usecase;

import com.wheres.api.eventDocument.domain.repository.EventDocumentRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteEventDocumentUseCase {

    private final EventDocumentRepository eventDocumentRepository;

    public DeleteEventDocumentUseCase(EventDocumentRepository eventDocumentRepository) {
        this.eventDocumentRepository = eventDocumentRepository;
    }

    public void execute(UUID eventId) {
        eventDocumentRepository.delete(eventId);
    }
}
