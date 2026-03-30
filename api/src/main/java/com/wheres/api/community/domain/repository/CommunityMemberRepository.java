package com.wheres.api.community.domain.repository;

import com.wheres.api.community.domain.entity.CommunityMember;
import com.wheres.api.community.domain.model.CommunityMemberStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommunityMemberRepository {

    CommunityMember save(CommunityMember membership);

    Optional<CommunityMember> findById(UUID id);

    Optional<CommunityMember> findByCommunityIdAndAccountId(UUID communityId, UUID accountId);

    long countByCommunityIdAndStatus(UUID communityId, CommunityMemberStatus status);

    List<CommunityMember> findByCommunityIdAndStatusOrderByCreatedAtAsc(UUID communityId, CommunityMemberStatus status);

    Page<CommunityMember> findByCommunityIdAndStatus(UUID communityId, CommunityMemberStatus status, Pageable pageable);

    void deleteById(UUID id);
}
