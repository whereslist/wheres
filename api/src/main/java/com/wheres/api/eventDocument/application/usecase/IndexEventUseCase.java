package com.wheres.api.eventDocument.application.usecase;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.eventDocument.domain.repository.EventDocumentRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexEventUseCase {

    private final EventDocumentRepository eventDocumentRepository;
    private final FollowRepository followRepository;

    public IndexEventUseCase(EventDocumentRepository eventDocumentRepository, FollowRepository followRepository) {
        this.eventDocumentRepository = eventDocumentRepository;
        this.followRepository = followRepository;
    }

    public void execute(Event event) {
        Long followerCount = followRepository.countFollowers(TargetType.EVENT, event.getId());
        eventDocumentRepository.save(event, followerCount);
    }
}
