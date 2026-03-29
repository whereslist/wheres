package com.wheres.api.message.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.message.application.dto.CreateMessageRequestDTO;
import com.wheres.api.message.domain.entity.Message;
import com.wheres.api.message.domain.repository.MessageRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.topic.domain.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateMessageUseCase {

    private final MessageRepository messageRepository;
    private final TopicRepository topicRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;
    private final PersonRepository personRepository;

    public CreateMessageUseCase(
            MessageRepository messageRepository,
            TopicRepository topicRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway,
            PersonRepository personRepository) {
        this.messageRepository = messageRepository;
        this.topicRepository = topicRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
        this.personRepository = personRepository;
    }

    @Transactional
    public Message execute(String topicSlug, CreateMessageRequestDTO dto) {
        Topic topic = topicRepository.findBySlug(topicSlug)
                .orElseThrow(() -> new RecordNotFoundException("topic " + topicSlug));

        Community community = communityRepository.findById(topic.getCommunityId())
                .orElseThrow(() -> new RecordNotFoundException("community"));

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        communityAccessService.requireActiveMember(community, accountId);

        var person = personRepository.findByAccountId(accountId)
                .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));

        Message message = Message.builder()
                .topicId(topic.getId())
                .authorAccountId(accountId)
                .authorAlias(person.getAlias())
                .content(dto.content().trim())
                .build();

        Message saved = messageRepository.save(message);

        topic.incrementMessageCount();
        topicRepository.save(topic);

        return saved;
    }
}
