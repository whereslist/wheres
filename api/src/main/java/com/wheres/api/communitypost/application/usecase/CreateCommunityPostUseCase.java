package com.wheres.api.communitypost.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.communitypost.application.dto.CreateCommunityPostRequestDTO;
import com.wheres.api.communitypost.domain.entity.CommunityPost;
import com.wheres.api.communitypost.domain.repository.CommunityPostRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CreateCommunityPostUseCase {

    private final CommunityPostRepository communityPostRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;
    private final PersonRepository personRepository;

    public CreateCommunityPostUseCase(
            CommunityPostRepository communityPostRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway,
            PersonRepository personRepository) {
        this.communityPostRepository = communityPostRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
        this.personRepository = personRepository;
    }

    public CommunityPost execute(String aliasName, CreateCommunityPostRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Community post payload is required");
        }

        Community community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        communityAccessService.requireActiveMember(community, accountId);

        Person person = personRepository.findByAccountId(accountId)
                .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));

        CommunityPost post = CommunityPost.builder()
                .slug(generateSlug())
                .communityId(community.getId())
                .authorAccountId(accountId)
                .authorAlias(person.getAlias())
                .content(dto.content().trim())
                .commentCount(0L)
                .reactionCount(0L)
                .build();

        return communityPostRepository.save(post);
    }

    private String generateSlug() {
        String uuid = UUID.randomUUID().toString();
        return "community-post-" + uuid.substring(0, 12);
    }
}
