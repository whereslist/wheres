package com.wheres.api.post.application.usecase;

import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GetPostBySlugUseCase {

    private final PostRepository postRepository;

    public GetPostBySlugUseCase(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public Post execute(String slug) {
        return postRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("post " + slug));
    }
}
