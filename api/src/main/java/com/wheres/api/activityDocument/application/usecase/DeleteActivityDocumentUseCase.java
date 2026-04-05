package com.wheres.api.activityDocument.application.usecase;

import com.wheres.api.activityDocument.domain.repository.ActivityDocumentRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteActivityDocumentUseCase {

    private final ActivityDocumentRepository activityDocumentRepository;

    public DeleteActivityDocumentUseCase(ActivityDocumentRepository activityDocumentRepository) {
        this.activityDocumentRepository = activityDocumentRepository;
    }

    public void execute(UUID activityId) {
        activityDocumentRepository.delete(activityId);
    }
}
