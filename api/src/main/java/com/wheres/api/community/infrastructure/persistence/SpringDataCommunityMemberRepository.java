package com.wheres.api.community.infrastructure.persistence;

import com.wheres.api.community.domain.model.CommunityMemberStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataCommunityMemberRepository extends JpaRepository<CommunityMemberEntity, UUID> {

    Optional<CommunityMemberEntity> findByCommunityIdAndAccountId(UUID communityId, UUID accountId);

    long countByCommunityIdAndStatus(UUID communityId, CommunityMemberStatus status);

    List<CommunityMemberEntity> findByCommunityIdAndStatusOrderByCreatedAtAsc(UUID communityId, CommunityMemberStatus status);
}
