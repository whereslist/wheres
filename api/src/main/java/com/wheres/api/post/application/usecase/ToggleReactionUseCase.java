package com.wheres.api.post.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.entity.Reaction;
import com.wheres.api.post.domain.model.ReactionType;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.post.domain.repository.ReactionRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class ToggleReactionUseCase {

    private final ReactionRepository reactionRepository;
    private final PostRepository postRepository;
    private final AccountGateway accountGateway;

    public ToggleReactionUseCase(
            ReactionRepository reactionRepository,
            PostRepository postRepository,
            AccountGateway accountGateway) {
        this.reactionRepository = reactionRepository;
        this.postRepository = postRepository;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public boolean execute(String postSlug) {
        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Post post = postRepository.findBySlug(postSlug)
                .orElseThrow(() -> new RecordNotFoundException("post " + postSlug));

        Optional<Reaction> existing = reactionRepository
                .findByPostIdAndOwnerAccountId(post.getId(), accountId);

        if (existing.isPresent()) {
            reactionRepository.delete(existing.get());
            post.decrementReactionCount();
            postRepository.save(post);
            return false;
        } else {
            Reaction reaction = new Reaction(
                    null,
                    post.getId(),
                    accountId,
                    ReactionType.LIKE,
                    null
            );
            reactionRepository.save(reaction);
            post.incrementReactionCount();
            postRepository.save(post);
            return true;
        }
    }
}
