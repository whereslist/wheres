package com.wheres.api.communitypost.domain.repository;

import com.wheres.api.communitypost.domain.entity.CommunityComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface CommunityCommentRepository {

    CommunityComment save(CommunityComment comment);

    Optional<CommunityComment> findById(UUID id);

    Page<CommunityComment> findByPostId(UUID postId, Pageable pageable);

    long countByPostId(UUID postId);

    void delete(CommunityComment comment);
}
