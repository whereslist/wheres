package com.wheres.api.topic.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.channel.domain.entity.Channel;
import com.wheres.api.channel.domain.repository.ChannelRepository;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.topic.application.dto.CreateTopicRequestDTO;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.topic.domain.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateTopicUseCase {

    private final TopicRepository topicRepository;
    private final ChannelRepository channelRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;
    private final PersonRepository personRepository;

    public CreateTopicUseCase(
            TopicRepository topicRepository,
            ChannelRepository channelRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway,
            PersonRepository personRepository) {
        this.topicRepository = topicRepository;
        this.channelRepository = channelRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
        this.personRepository = personRepository;
    }

    @Transactional
    public Topic execute(String channelSlug, CreateTopicRequestDTO dto) {
        Channel channel = channelRepository.findBySlug(channelSlug)
                .orElseThrow(() -> new RecordNotFoundException("channel " + channelSlug));

        Community community = communityRepository.findById(channel.getCommunityId())
                .orElseThrow(() -> new RecordNotFoundException("community"));

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        communityAccessService.requireActiveMember(community, accountId);

        var person = personRepository.findByAccountId(accountId)
                .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));

        Topic topic = Topic.builder()
                .slug(generateSlug(dto.title(), UUID.randomUUID().toString().substring(0, 6)))
                .channelId(channel.getId())
                .communityId(community.getId())
                .authorAccountId(accountId)
                .authorAlias(person.getAlias())
                .title(dto.title().trim())
                .pinned(false)
                .messageCount(0L)
                .build();

        return topicRepository.save(topic);
    }

    private String generateSlug(String title, String suffix) {
        String base = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        if (base.isEmpty()) base = "topic";
        return base + "-" + suffix;
    }
}
