package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.entity.CommunityMember;
import com.wheres.api.community.domain.model.CommunityRole;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveCommunityUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final AccountGateway accountGateway;

    public LeaveCommunityUseCase(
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

        CommunityMember membership = communityMemberRepository.findByCommunityIdAndAccountId(community.getId(), account.getId())
                .orElseThrow(AccessForbiddenException::new);

        if (membership.getRole() == CommunityRole.OWNER) {
            throw new AccessForbiddenException();
        }

        communityMemberRepository.deleteById(membership.getId());
    }
}
