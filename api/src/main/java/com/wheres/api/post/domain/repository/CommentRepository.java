package com.wheres.api.post.domain.repository;

import com.wheres.api.post.domain.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface CommentRepository {

    Comment save(Comment comment);

    Optional<Comment> findById(UUID id);

    Page<Comment> findByPostId(UUID postId, Pageable pageable);

    long countByPostId(UUID postId);

    void delete(Comment comment);
}
