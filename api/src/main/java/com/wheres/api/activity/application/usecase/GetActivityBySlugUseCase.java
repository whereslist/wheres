package com.wheres.api.activity.application.usecase;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GetActivityBySlugUseCase {

    private final ActivityRepository activityRepository;

    public GetActivityBySlugUseCase(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    public Activity execute(String slug) {
        return activityRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("activity " + slug));
    }
}
