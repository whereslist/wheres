package com.wheres.api.postDocument.application.usecase;

import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.postDocument.domain.repository.PostDocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexPostUseCase {

    private final PostDocumentRepository postDocumentRepository;

    public IndexPostUseCase(PostDocumentRepository postDocumentRepository) {
        this.postDocumentRepository = postDocumentRepository;
    }

    public void execute(Post post) {
        postDocumentRepository.save(post);
    }
}
