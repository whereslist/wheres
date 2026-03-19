package com.wheres.api.postDocument.domain.repository;

import com.wheres.api.post.domain.entity.Post;

import java.util.UUID;

public interface PostDocumentRepository {
    void save(Post post);
    void delete(UUID id);
}
