package com.wheres.api.communitypost.application.usecase;

import com.wheres.api.communitypost.domain.entity.CommunityComment;
import com.wheres.api.communitypost.domain.entity.CommunityPost;
import com.wheres.api.communitypost.domain.repository.CommunityCommentRepository;
import com.wheres.api.communitypost.domain.repository.CommunityPostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class ListCommunityCommentsUseCase {

    private final CommunityPostRepository postRepository;
    private final CommunityCommentRepository commentRepository;

    public ListCommunityCommentsUseCase(
            CommunityPostRepository postRepository,
            CommunityCommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    public Page<CommunityComment> execute(String postSlug, int page, int size) {
        CommunityPost post = postRepository.findBySlug(postSlug)
                .orElseThrow(() -> new RecordNotFoundException("post " + postSlug));

        return commentRepository.findByPostId(post.getId(), PageRequest.of(page, size));
    }
}
