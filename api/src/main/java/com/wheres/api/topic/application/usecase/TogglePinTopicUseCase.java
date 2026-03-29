package com.wheres.api.topic.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.topic.domain.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TogglePinTopicUseCase {

    private final TopicRepository topicRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;

    public TogglePinTopicUseCase(
            TopicRepository topicRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway) {
        this.topicRepository = topicRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public boolean execute(String topicSlug) {
        Topic topic = topicRepository.findBySlug(topicSlug)
                .orElseThrow(() -> new RecordNotFoundException("topic " + topicSlug));

        Community community = communityRepository.findById(topic.getCommunityId())
                .orElseThrow(() -> new RecordNotFoundException("community"));

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        communityAccessService.requireRequestManager(community, accountId);

        topic.setPinned(!topic.isPinned());
        topicRepository.save(topic);
        return topic.isPinned();
    }
}
