package com.wheres.api.post.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.post.application.dto.UpdatePostRequestDTO;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.event.PostSavedEvent;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class UpdatePostUseCase {

    private final PostRepository postRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;

    public UpdatePostUseCase(
            PostRepository postRepository,
            AccountGateway accountGateway,
            ApplicationEventPublisher eventPublisher) {
        this.postRepository = postRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
    }

    public Post execute(String slug, UpdatePostRequestDTO dto) {
        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Post post = postRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("post " + slug));

        if (!post.getOwnerAccountId().equals(accountId)) {
            throw new IllegalArgumentException("Not authorized to update this post");
        }

        if (dto.content() != null && !dto.content().isBlank()) {
            post.setContent(dto.content());
        }
        if (dto.mentionedAliasNames() != null) {
            post.setMentionedAliasNames(dto.mentionedAliasNames());
        }
        post.setUpdatedAt(Instant.now());

        Post saved = postRepository.save(post);
        eventPublisher.publishEvent(new PostSavedEvent(saved));
        return saved;
    }
}
