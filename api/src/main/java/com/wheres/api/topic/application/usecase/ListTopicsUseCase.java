package com.wheres.api.topic.application.usecase;

import com.wheres.api.channel.domain.entity.Channel;
import com.wheres.api.channel.domain.repository.ChannelRepository;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.topic.application.dto.TopicResponseDTO;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.topic.domain.repository.TopicRepository;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

@Service
public class ListTopicsUseCase {

    private final TopicRepository topicRepository;
    private final ChannelRepository channelRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final PersonRepository personRepository;
    private final StorageGateway storageGateway;

    public ListTopicsUseCase(
            TopicRepository topicRepository,
            ChannelRepository channelRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            PersonRepository personRepository,
            StorageGateway storageGateway) {
        this.topicRepository = topicRepository;
        this.channelRepository = channelRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.personRepository = personRepository;
        this.storageGateway = storageGateway;
    }

    public Page<TopicResponseDTO> execute(String channelSlug, Pageable pageable) {
        Channel channel = channelRepository.findBySlug(channelSlug)
                .orElseThrow(() -> new RecordNotFoundException("channel " + channelSlug));

        Community community = communityRepository.findById(channel.getCommunityId())
                .orElseThrow(() -> new RecordNotFoundException("community"));

        communityAccessService.assertCanViewContent(community);

        Page<Topic> topics = topicRepository.findByChannelId(channel.getId(), pageable);

        Set<UUID> accountIds = new HashSet<>();
        topics.forEach(t -> accountIds.add(t.getAuthorAccountId()));

        Map<UUID, String> photoMap = new HashMap<>();
        if (!accountIds.isEmpty()) {
            personRepository.findAllByAccountIdIn(accountIds).forEach(p -> {
                if (p.getPhotoUrl() != null) {
                    photoMap.put(p.getAccountId(), p.getPhotoUrl());
                }
            });
        }

        return topics.map(t -> {
            String photoUrl = photoMap.get(t.getAuthorAccountId());
            if (photoUrl != null && !photoUrl.isBlank()
                    && !photoUrl.startsWith("http://") && !photoUrl.startsWith("https://")) {
                photoUrl = storageGateway.generateTemporaryAccessUrl(photoUrl, Duration.ofMinutes(5));
            }
            return new TopicResponseDTO(
                    t.getSlug(),
                    t.getTitle(),
                    t.getAuthorAliasName(),
                    photoUrl,
                    t.isPinned(),
                    t.getMessageCount(),
                    t.getLastActivityAt(),
                    t.getCreatedAt()
            );
        });
    }
}
