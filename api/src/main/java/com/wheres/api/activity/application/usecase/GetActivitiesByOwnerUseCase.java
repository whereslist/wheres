package com.wheres.api.activity.application.usecase;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class GetActivitiesByOwnerUseCase {

    private final ActivityRepository activityRepository;

    public GetActivitiesByOwnerUseCase(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    public Page<Activity> execute(String ownerAliasName, Pageable pageable) {
        return activityRepository.findByOwnerAliasName(ownerAliasName, pageable);
    }
}
