package com.wheres.api.communitypost.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.communitypost.application.dto.CreateCommunityCommentRequestDTO;
import com.wheres.api.communitypost.domain.entity.CommunityComment;
import com.wheres.api.communitypost.domain.entity.CommunityPost;
import com.wheres.api.communitypost.domain.repository.CommunityCommentRepository;
import com.wheres.api.communitypost.domain.repository.CommunityPostRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateCommunityCommentUseCase {

    private final CommunityPostRepository postRepository;
    private final CommunityCommentRepository commentRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;
    private final PersonRepository personRepository;

    public CreateCommunityCommentUseCase(
            CommunityPostRepository postRepository,
            CommunityCommentRepository commentRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway,
            PersonRepository personRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
        this.personRepository = personRepository;
    }

    @Transactional
    public CommunityComment execute(String postSlug, CreateCommunityCommentRequestDTO dto) {
        CommunityPost post = postRepository.findBySlug(postSlug)
                .orElseThrow(() -> new RecordNotFoundException("post " + postSlug));

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        var community = communityRepository.findById(post.getCommunityId())
                .orElseThrow(() -> new RecordNotFoundException("community"));

        communityAccessService.requireActiveMember(community, accountId);

        var person = personRepository.findByAccountId(accountId)
                .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));

        CommunityComment comment = new CommunityComment(
                null,
                post.getId(),
                accountId,
                person.getAlias(),
                dto.content().trim(),
                null
        );

        CommunityComment saved = commentRepository.save(comment);

        post.incrementCommentCount();
        postRepository.save(post);

        return saved;
    }
}
