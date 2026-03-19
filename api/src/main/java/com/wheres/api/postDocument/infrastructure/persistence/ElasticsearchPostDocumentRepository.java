package com.wheres.api.postDocument.infrastructure.persistence;

import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.postDocument.domain.repository.PostDocumentRepository;
import com.wheres.api.postDocument.infrastructure.mapper.PostDocumentMapper;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class ElasticsearchPostDocumentRepository implements PostDocumentRepository {

    private final SpringDataElasticsearchPostDocumentRepository springDataRepo;
    private final PostDocumentMapper postDocumentMapper;

    public ElasticsearchPostDocumentRepository(
            SpringDataElasticsearchPostDocumentRepository springDataRepo,
            PostDocumentMapper postDocumentMapper) {
        this.springDataRepo = springDataRepo;
        this.postDocumentMapper = postDocumentMapper;
    }

    @Override
    public void save(Post post) {
        springDataRepo.save(postDocumentMapper.toDocument(post));
    }

    @Override
    public void delete(UUID postId) {
        springDataRepo.deleteById(postId);
    }
}
