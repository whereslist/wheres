package com.wheres.api.post.infrastructure.persistence;

import com.wheres.api.post.domain.entity.Comment;
import com.wheres.api.post.domain.repository.CommentRepository;
import com.wheres.api.post.infrastructure.mapper.CommentMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaCommentRepository implements CommentRepository {

    private final SpringDataCommentRepository springDataCommentRepository;
    private final CommentMapper commentMapper;

    public JpaCommentRepository(
            SpringDataCommentRepository springDataCommentRepository,
            CommentMapper commentMapper) {
        this.springDataCommentRepository = springDataCommentRepository;
        this.commentMapper = commentMapper;
    }

    @Override
    public Comment save(Comment comment) {
        CommentEntity entity = commentMapper.toEntity(comment);
        CommentEntity saved = springDataCommentRepository.save(entity);
        return commentMapper.toDomain(saved);
    }

    @Override
    public Optional<Comment> findById(UUID id) {
        return springDataCommentRepository.findById(id)
                .map(commentMapper::toDomain);
    }

    @Override
    public Page<Comment> findByPostId(UUID postId, Pageable pageable) {
        return springDataCommentRepository.findByPostIdOrderByCreatedAtAsc(postId, pageable)
                .map(commentMapper::toDomain);
    }

    @Override
    public long countByPostId(UUID postId) {
        return springDataCommentRepository.countByPostId(postId);
    }

    @Override
    public void delete(Comment comment) {
        springDataCommentRepository.findById(comment.getId())
                .ifPresent(springDataCommentRepository::delete);
    }
}
