package com.wheres.api.post.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class GetMyPostsUseCase {

    private final PostRepository postRepository;
    private final AccountGateway accountGateway;

    public GetMyPostsUseCase(PostRepository postRepository, AccountGateway accountGateway) {
        this.postRepository = postRepository;
        this.accountGateway = accountGateway;
    }

    public Page<Post> execute(int page, int size) {
        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();
        return postRepository.findByOwnerAccountId(accountId, PageRequest.of(page, size));
    }
}
