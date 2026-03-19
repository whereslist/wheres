package com.wheres.api.post.application.usecase;

import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class GetPostsByOwnerUseCase {

    private final PostRepository postRepository;

    public GetPostsByOwnerUseCase(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public Page<Post> execute(String ownerAliasName, int page, int size) {
        return postRepository.findActiveByOwnerAliasName(ownerAliasName, PageRequest.of(page, size));
    }
}
