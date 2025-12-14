package com.wheres.api.follow.application.usecase;

import com.wheres.api.follow.domain.entity.Follow;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.util.UUID;

@Service
@Validated
public class FollowUseCase {

    private final FollowRepository followRepository;
    private final ApplicationEventPublisher eventPublisher;

    public FollowUseCase(FollowRepository followRepository,
                         ApplicationEventPublisher eventPublisher) {
        this.followRepository = followRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(UUID followerId, TargetType targetType, UUID targetId) {
        if (followRepository.findByFollowerAndTarget(followerId, targetType, targetId).isPresent()) return;
        var f = new Follow(null, followerId, targetType, targetId, Instant.now());
        var saved = followRepository.save(f);
        //eventPublisher.publishEvent(new FollowCreatedEvent(saved.getFollowerId(), saved.getTargetType(), saved.getTargetId()));
    }


}
