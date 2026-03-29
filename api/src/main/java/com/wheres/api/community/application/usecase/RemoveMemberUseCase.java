package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.CommunityMember;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RemoveMemberUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;

    public RemoveMemberUseCase(
            CommunityRepository communityRepository,
            CommunityMemberRepository communityMemberRepository,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway) {
        this.communityRepository = communityRepository;
        this.communityMemberRepository = communityMemberRepository;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public void execute(String aliasName, UUID memberId) {
        var community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        communityAccessService.requireRequestManager(community, accountId);

        CommunityMember target = communityMemberRepository.findById(memberId)
                .orElseThrow(() -> new RecordNotFoundException("member " + memberId));

        if (!target.getCommunityId().equals(community.getId())) {
            throw new RecordNotFoundException("member " + memberId);
        }

        if (target.getRole() == CommunityRole.OWNER) {
            throw new AccessForbiddenException();
        }

        target.setStatus(CommunityMemberStatus.BANNED);
        communityMemberRepository.save(target);
    }
}
