package com.wheres.api.follow.application.usecase;

import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Service
@Validated
public class UnfollowUseCase {
    private final FollowRepository followRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UnfollowUseCase(FollowRepository followRepository,
                           ApplicationEventPublisher eventPublisher) {
        this.followRepository = followRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(UUID followerId, TargetType targetType, UUID targetId) {
        followRepository.deleteByFollowerAndTarget(followerId, targetType, targetId);
        //eventPublisher.publishEvent(new FollowRemovedEvent(followerId, targetType, targetId));
    }
}
