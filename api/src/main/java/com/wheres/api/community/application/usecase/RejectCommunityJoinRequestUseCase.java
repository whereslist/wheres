package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RejectCommunityJoinRequestUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;

    public RejectCommunityJoinRequestUseCase(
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

        var account = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"));

        communityAccessService.requireRequestManager(community, account.getId());

        var membership = communityMemberRepository.findById(memberId)
                .orElseThrow(() -> new RecordNotFoundException("community member " + memberId));

        if (!community.getId().equals(membership.getCommunityId())) {
            throw new RecordNotFoundException("community member " + memberId);
        }

        membership.setStatus(CommunityMemberStatus.REJECTED);
        communityMemberRepository.save(membership);
    }
}
