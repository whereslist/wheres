package com.wheres.api.communitypost.domain.repository;

import com.wheres.api.communitypost.domain.entity.CommunityPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface CommunityPostRepository {

    CommunityPost save(CommunityPost post);

    Optional<CommunityPost> findById(UUID id);

    Optional<CommunityPost> findBySlug(String slug);

    Page<CommunityPost> findByCommunityId(UUID communityId, Pageable pageable);

    Page<CommunityPost> findPinnedByCommunityId(UUID communityId, Pageable pageable);
}
