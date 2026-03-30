package com.wheres.api.community.infrastructure.persistence;

import com.wheres.api.community.domain.entity.CommunityMember;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaCommunityMemberRepository implements CommunityMemberRepository {

    private final SpringDataCommunityMemberRepository springDataRepository;

    public JpaCommunityMemberRepository(SpringDataCommunityMemberRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public CommunityMember save(CommunityMember membership) {
        return toDomain(springDataRepository.save(toEntity(membership)));
    }

    @Override
    public Optional<CommunityMember> findById(UUID id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<CommunityMember> findByCommunityIdAndAccountId(UUID communityId, UUID accountId) {
        return springDataRepository.findByCommunityIdAndAccountId(communityId, accountId).map(this::toDomain);
    }

    @Override
    public long countByCommunityIdAndStatus(UUID communityId, CommunityMemberStatus status) {
        return springDataRepository.countByCommunityIdAndStatus(communityId, status);
    }

    @Override
    public List<CommunityMember> findByCommunityIdAndStatusOrderByCreatedAtAsc(UUID communityId, CommunityMemberStatus status) {
        return springDataRepository.findByCommunityIdAndStatusOrderByCreatedAtAsc(communityId, status)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Page<CommunityMember> findByCommunityIdAndStatus(UUID communityId, CommunityMemberStatus status, Pageable pageable) {
        return springDataRepository.findByCommunityIdAndStatusOrderByCreatedAtAsc(communityId, status, pageable)
                .map(this::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        springDataRepository.deleteById(id);
    }

    private CommunityMember toDomain(CommunityMemberEntity entity) {
        return CommunityMember.builder()
                .id(entity.getId())
                .communityId(entity.getCommunityId())
                .accountId(entity.getAccountId())
                .role(entity.getRole())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private CommunityMemberEntity toEntity(CommunityMember membership) {
        CommunityMemberEntity entity = new CommunityMemberEntity();
        entity.setId(membership.getId());
        entity.setCommunityId(membership.getCommunityId());
        entity.setAccountId(membership.getAccountId());
        entity.setRole(membership.getRole());
        entity.setStatus(membership.getStatus());
        entity.setCreatedAt(membership.getCreatedAt());
        entity.setUpdatedAt(membership.getUpdatedAt());
        return entity;
    }
}
