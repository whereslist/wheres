package com.wheres.api.post.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.model.PostStatus;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.postDocument.domain.repository.PostDocumentRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DeletePostUseCase {

    private final PostRepository postRepository;
    private final AccountGateway accountGateway;
    private final PostDocumentRepository postDocumentRepository;

    public DeletePostUseCase(
            PostRepository postRepository,
            AccountGateway accountGateway,
            PostDocumentRepository postDocumentRepository) {
        this.postRepository = postRepository;
        this.accountGateway = accountGateway;
        this.postDocumentRepository = postDocumentRepository;
    }

    public void execute(String slug) {
        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Post post = postRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("post " + slug));

        if (!post.getOwnerAccountId().equals(accountId)) {
            throw new IllegalArgumentException("Not authorized to delete this post");
        }

        post.setStatus(PostStatus.DELETED);
        postRepository.save(post);
        postDocumentRepository.delete(post.getId());
    }
}
