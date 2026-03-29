package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.entity.CommunityMember;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;
import com.wheres.api.community.domain.model.CommunityVisibility;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JoinCommunityUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final AccountGateway accountGateway;

    public JoinCommunityUseCase(
            CommunityRepository communityRepository,
            CommunityMemberRepository communityMemberRepository,
            AccountGateway accountGateway) {
        this.communityRepository = communityRepository;
        this.communityMemberRepository = communityMemberRepository;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public void execute(String aliasName) {
        Community community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        var account = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"));

        CommunityMember membership = communityMemberRepository
                .findByCommunityIdAndAccountId(community.getId(), account.getId())
                .orElse(CommunityMember.builder()
                        .communityId(community.getId())
                        .accountId(account.getId())
                        .role(CommunityRole.MEMBER)
                        .build());

        if (membership.getStatus() == CommunityMemberStatus.BANNED) {
            throw new AccessForbiddenException();
        }

        if (membership.getStatus() == CommunityMemberStatus.ACTIVE
                || membership.getStatus() == CommunityMemberStatus.PENDING) {
            return;
        }

        membership.setStatus(community.getVisibility() == CommunityVisibility.PUBLIC
                ? CommunityMemberStatus.ACTIVE
                : CommunityMemberStatus.PENDING);
        membership.setRole(membership.getRole() == null ? CommunityRole.MEMBER : membership.getRole());

        communityMemberRepository.save(membership);
    }
}
