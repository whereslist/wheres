package com.wheres.api.post.application.usecase;

import com.wheres.api.post.domain.entity.Comment;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.CommentRepository;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class GetCommentsByPostUseCase {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public GetCommentsByPostUseCase(
            CommentRepository commentRepository,
            PostRepository postRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    public Page<Comment> execute(String postSlug, int page, int size) {
        Post post = postRepository.findBySlug(postSlug)
                .orElseThrow(() -> new RecordNotFoundException("post " + postSlug));
        return commentRepository.findByPostId(post.getId(), PageRequest.of(page, size));
    }
}
