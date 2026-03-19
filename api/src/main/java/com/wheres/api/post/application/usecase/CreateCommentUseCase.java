package com.wheres.api.post.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.post.application.dto.CreateCommentRequestDTO;
import com.wheres.api.post.domain.entity.Comment;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.CommentRepository;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateCommentUseCase {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final AccountGateway accountGateway;
    private final PersonRepository personRepository;

    public CreateCommentUseCase(
            CommentRepository commentRepository,
            PostRepository postRepository,
            AccountGateway accountGateway,
            PersonRepository personRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.accountGateway = accountGateway;
        this.personRepository = personRepository;
    }

    @Transactional
    public Comment execute(String postSlug, CreateCommentRequestDTO dto) {
        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Post post = postRepository.findBySlug(postSlug)
                .orElseThrow(() -> new RecordNotFoundException("post " + postSlug));

        Person person = personRepository.findByAccountId(accountId)
                .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));

        Comment comment = new Comment(
                null,
                post.getId(),
                accountId,
                person.getAlias(),
                dto.content(),
                null
        );

        Comment saved = commentRepository.save(comment);

        post.incrementCommentCount();
        postRepository.save(post);

        return saved;
    }
}
