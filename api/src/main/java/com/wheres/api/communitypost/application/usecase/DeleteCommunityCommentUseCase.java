package com.wheres.api.communitypost.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.communitypost.domain.entity.CommunityComment;
import com.wheres.api.communitypost.domain.entity.CommunityPost;
import com.wheres.api.communitypost.domain.repository.CommunityCommentRepository;
import com.wheres.api.communitypost.domain.repository.CommunityPostRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeleteCommunityCommentUseCase {

    private final CommunityCommentRepository commentRepository;
    private final CommunityPostRepository postRepository;
    private final AccountGateway accountGateway;

    public DeleteCommunityCommentUseCase(
            CommunityCommentRepository commentRepository,
            CommunityPostRepository postRepository,
            AccountGateway accountGateway) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public void execute(UUID commentId) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        CommunityComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RecordNotFoundException("comment " + commentId));

        if (!comment.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        commentRepository.delete(comment);

        postRepository.findById(comment.getPostId()).ifPresent(post -> {
            post.decrementCommentCount();
            postRepository.save(post);
        });
    }
}
