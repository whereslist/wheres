package com.wheres.api.activity.application.usecase;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.community.application.service.CommunityAccessService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class GetActivitiesByOwnerUseCase {

    private final ActivityRepository activityRepository;
    private final CommunityAccessService communityAccessService;

    public GetActivitiesByOwnerUseCase(
            ActivityRepository activityRepository,
            CommunityAccessService communityAccessService) {
        this.activityRepository = activityRepository;
        this.communityAccessService = communityAccessService;
    }

    public Page<Activity> execute(String ownerAliasName, Pageable pageable) {
        communityAccessService.assertCanViewContent(ownerAliasName);
        return activityRepository.findByOwnerAliasName(ownerAliasName, pageable);
    }
}
