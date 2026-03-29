package com.wheres.api.message.application.usecase;

import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.message.application.dto.MessageResponseDTO;
import com.wheres.api.message.domain.entity.Message;
import com.wheres.api.message.domain.repository.MessageRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.topic.domain.repository.TopicRepository;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

@Service
public class ListMessagesUseCase {

    private final MessageRepository messageRepository;
    private final TopicRepository topicRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final PersonRepository personRepository;
    private final StorageGateway storageGateway;

    public ListMessagesUseCase(
            MessageRepository messageRepository,
            TopicRepository topicRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            PersonRepository personRepository,
            StorageGateway storageGateway) {
        this.messageRepository = messageRepository;
        this.topicRepository = topicRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.personRepository = personRepository;
        this.storageGateway = storageGateway;
    }

    public Page<MessageResponseDTO> execute(String topicSlug, Pageable pageable) {
        Topic topic = topicRepository.findBySlug(topicSlug)
                .orElseThrow(() -> new RecordNotFoundException("topic " + topicSlug));

        Community community = communityRepository.findById(topic.getCommunityId())
                .orElseThrow(() -> new RecordNotFoundException("community"));

        communityAccessService.assertCanViewContent(community);

        Page<Message> messages = messageRepository.findByTopicId(topic.getId(), pageable);

        Set<UUID> accountIds = new HashSet<>();
        messages.forEach(m -> accountIds.add(m.getAuthorAccountId()));

        Map<UUID, String> photoMap = new HashMap<>();
        if (!accountIds.isEmpty()) {
            personRepository.findAllByAccountIdIn(accountIds).forEach(p -> {
                if (p.getPhotoUrl() != null) {
                    photoMap.put(p.getAccountId(), p.getPhotoUrl());
                }
            });
        }

        return messages.map(m -> {
            String photoUrl = photoMap.get(m.getAuthorAccountId());
            if (photoUrl != null && !photoUrl.isBlank()
                    && !photoUrl.startsWith("http://") && !photoUrl.startsWith("https://")) {
                photoUrl = storageGateway.generateTemporaryAccessUrl(photoUrl, Duration.ofMinutes(5));
            }
            return new MessageResponseDTO(
                    m.getId(),
                    m.getAuthorAliasName(),
                    photoUrl,
                    m.getContent(),
                    m.getCreatedAt()
            );
        });
    }
}
