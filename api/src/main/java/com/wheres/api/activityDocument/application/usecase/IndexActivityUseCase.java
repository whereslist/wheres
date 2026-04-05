package com.wheres.api.activityDocument.application.usecase;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activityDocument.domain.repository.ActivityDocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexActivityUseCase {

    private final ActivityDocumentRepository activityDocumentRepository;

    public IndexActivityUseCase(ActivityDocumentRepository activityDocumentRepository) {
        this.activityDocumentRepository = activityDocumentRepository;
    }

    public void execute(Activity activity) {
        activityDocumentRepository.save(activity);
    }
}
