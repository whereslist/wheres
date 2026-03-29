package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.CommunityMember;
import com.wheres.api.community.domain.model.CommunityRole;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateMemberRoleUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;

    public UpdateMemberRoleUseCase(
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
    public void execute(String aliasName, UUID memberId, CommunityRole newRole) {
        var community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        communityAccessService.requireRequestManager(community, accountId);

        if (newRole == CommunityRole.OWNER) {
            throw new AccessForbiddenException();
        }

        CommunityMember target = communityMemberRepository.findById(memberId)
                .orElseThrow(() -> new RecordNotFoundException("member " + memberId));

        if (!target.getCommunityId().equals(community.getId())) {
            throw new RecordNotFoundException("member " + memberId);
        }

        if (target.getRole() == CommunityRole.OWNER) {
            throw new AccessForbiddenException();
        }

        target.setRole(newRole);
        communityMemberRepository.save(target);
    }
}
