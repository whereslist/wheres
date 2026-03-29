package com.wheres.api.community.application.service;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.entity.CommunityMember;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;
import com.wheres.api.community.domain.model.CommunityVisibility;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class CommunityAccessService {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final AccountGateway accountGateway;

    public CommunityAccessService(
            CommunityRepository communityRepository,
            CommunityMemberRepository communityMemberRepository,
            AccountGateway accountGateway) {
        this.communityRepository = communityRepository;
        this.communityMemberRepository = communityMemberRepository;
        this.accountGateway = accountGateway;
    }

    public ViewerState buildViewerState(Community community) {
        long membersCount = communityMemberRepository.countByCommunityIdAndStatus(
                community.getId(), CommunityMemberStatus.ACTIVE);

        Optional<UUID> accountId = accountGateway.getSessionAccount().map(account -> account.getId());
        Optional<CommunityMember> membership = accountId.flatMap(id -> findMembership(community, id));

        boolean isActiveMember = membership
                .map(member -> member.getStatus() == CommunityMemberStatus.ACTIVE)
                .orElse(false);

        boolean canViewContent = community.getVisibility() == CommunityVisibility.PUBLIC || isActiveMember;
        boolean canManageRequests = membership
                .filter(member -> member.getStatus() == CommunityMemberStatus.ACTIVE)
                .map(member -> member.getRole() == CommunityRole.OWNER || member.getRole() == CommunityRole.ADMIN)
                .orElse(false);

        long pendingRequestsCount = canManageRequests
                ? communityMemberRepository.countByCommunityIdAndStatus(community.getId(), CommunityMemberStatus.PENDING)
                : 0L;

        return new ViewerState(
                membersCount,
                membership.map(CommunityMember::getStatus).orElse(null),
                membership.map(CommunityMember::getRole).orElse(null),
                canViewContent,
                canManageRequests,
                pendingRequestsCount
        );
    }

    public Optional<CommunityMember> getCurrentMembership(Community community) {
        return accountGateway.getSessionAccount()
                .map(account -> account.getId())
                .flatMap(accountId -> findMembership(community, accountId));
    }

    public void assertCanViewContent(String ownerAliasName) {
        communityRepository.findByAliasName(ownerAliasName).ifPresent(community -> {
            if (!buildViewerState(community).canViewContent()) {
                throw new AccessForbiddenException();
            }
        });
    }

    public void assertCanViewContent(Community community) {
        if (!buildViewerState(community).canViewContent()) {
            throw new AccessForbiddenException();
        }
    }

    public CommunityMember requireRequestManager(Community community, UUID accountId) {
        CommunityMember membership = findMembership(community, accountId)
                .orElseThrow(AccessForbiddenException::new);

        if (membership.getStatus() != CommunityMemberStatus.ACTIVE) {
            throw new AccessForbiddenException();
        }

        if (membership.getRole() != CommunityRole.OWNER && membership.getRole() != CommunityRole.ADMIN) {
            throw new AccessForbiddenException();
        }

        return membership;
    }

    public CommunityMember requireActiveMember(Community community, UUID accountId) {
        CommunityMember membership = findMembership(community, accountId)
                .orElseThrow(AccessForbiddenException::new);

        if (membership.getStatus() != CommunityMemberStatus.ACTIVE) {
            throw new AccessForbiddenException();
        }

        return membership;
    }

    private Optional<CommunityMember> findMembership(Community community, UUID accountId) {
        return communityMemberRepository.findByCommunityIdAndAccountId(community.getId(), accountId)
                .or(() -> {
                    if (community.getOwnerAccountId() != null && community.getOwnerAccountId().equals(accountId)) {
                        return Optional.of(CommunityMember.builder()
                                .communityId(community.getId())
                                .accountId(accountId)
                                .role(CommunityRole.OWNER)
                                .status(CommunityMemberStatus.ACTIVE)
                                .build());
                    }
                    return Optional.empty();
                });
    }

    public record ViewerState(
            long membersCount,
            CommunityMemberStatus membershipStatus,
            CommunityRole membershipRole,
            boolean canViewContent,
            boolean canManageRequests,
            long pendingRequestsCount
    ) {
    }
}
