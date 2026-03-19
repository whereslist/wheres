package com.wheres.api.post.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.post.domain.entity.Comment;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.CommentRepository;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeleteCommentUseCase {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final AccountGateway accountGateway;

    public DeleteCommentUseCase(
            CommentRepository commentRepository,
            PostRepository postRepository,
            AccountGateway accountGateway) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public void execute(String postSlug, UUID commentId) {
        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Post post = postRepository.findBySlug(postSlug)
                .orElseThrow(() -> new RecordNotFoundException("post " + postSlug));

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RecordNotFoundException("comment " + commentId));

        if (!comment.getOwnerAccountId().equals(accountId) && !post.getOwnerAccountId().equals(accountId)) {
            throw new IllegalArgumentException("Not authorized to delete this comment");
        }

        commentRepository.delete(comment);

        post.decrementCommentCount();
        postRepository.save(post);
    }
}
