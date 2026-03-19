package com.wheres.api.post.application.usecase;

import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class IncrementPostViewUseCase {

    private final PostRepository postRepository;

    public IncrementPostViewUseCase(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public void execute(String slug) {
        Post post = postRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("post " + slug));
        post.incrementViewCount();
        postRepository.save(post);
    }
}
